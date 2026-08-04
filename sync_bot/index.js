require('dotenv').config();
const { createClient } = require('@supabase/supabase-js');
const { Rcon } = require('rcon-client');
const util = require('minecraft-server-util');
const fs = require('fs');
const yaml = require('js-yaml');
const path = require('path');

const supabase = createClient(process.env.SUPABASE_URL, process.env.SUPABASE_KEY);

const RCON_HOST = process.env.RCON_HOST || '127.0.0.1';
const RCON_PORT = parseInt(process.env.RCON_PORT || '25575', 10);
const RCON_PASSWORD = process.env.RCON_PASSWORD || 'your_rcon_password';
const MC_PORT = 25565; // default port for ping

async function sendRconCommands(username, rank) {
    const rcon = await Rcon.connect({
        host: RCON_HOST, port: RCON_PORT, password: RCON_PASSWORD
    });

    try {
        console.log(`Setting rank for ${username} to ${rank}`);
        await rcon.send(`lp user ${username} parent add ${rank}`);

        console.log(`Broadcasting donat purchase for ${username}`);
        await rcon.send(`tellraw @a {"text":"\\n⭐ Игрок ${username} купил донат ${rank.toUpperCase()} на нашем сайте! \\n🔗 https://fablecraft-mc.vercel.app\\n","color":"gold"}`);
    } finally {
        rcon.end();
    }
}

async function checkDonations() {
    try {
        const { data: pending, error } = await supabase
            .from('donations')
            .select('*')
            .eq('status', 'pending');

        if (error) {
            console.error('Error fetching donations:', error);
            return;
        }

        for (const donation of pending) {
            console.log(`Processing donation ID: ${donation.id} for ${donation.username} (${donation.rank})`);
            
            try {
                await sendRconCommands(donation.username, donation.rank);
                
                const { error: updateError } = await supabase
                    .from('donations')
                    .update({ status: 'completed' })
                    .eq('id', donation.id);
                    
                if (updateError) {
                    console.error(`Failed to update status for ${donation.id}:`, updateError);
                } else {
                    console.log(`Successfully processed and marked donation ${donation.id} as completed.`);
                }
            } catch (err) {
                console.error(`RCON not available or failed for ${donation.id}. It will remain pending in the database and retry when server is online.`);
            }
        }
    } catch (err) {
        console.error('Unexpected error in checkDonations:', err);
    }
}

async function syncServerStatus() {
    try {
        const status = await util.status(RCON_HOST, MC_PORT, { timeout: 3000 });
        console.log(`Server online: ${status.players.online}/${status.players.max}`);
        
        await supabase.from('server_status').upsert({
            id: 1,
            is_online: true,
            online_players: status.players.online,
            max_players: status.players.max
        });
    } catch (error) {
        console.log(`Server is offline. Marking in Supabase.`);
        await supabase.from('server_status').upsert({
            id: 1,
            is_online: false,
            online_players: 0,
            max_players: 0
        });
    }
}

async function syncLeaderboard() {
    try {
        const statsPath = path.join(__dirname, '..', 'plugins', 'Skript', 'logs', 'stats_sync.log');
        if (!fs.existsSync(statsPath)) return;
        
        const fileContents = fs.readFileSync(statsPath, 'utf8');
        const lines = fileContents.split('\n');
        
        const playerStatsMap = {}; 
        for (const line of lines) {
            if (line.includes('USER_STATS|')) {
                const parts = line.split('USER_STATS|')[1].split('|');
                if (parts.length >= 6) {
                    playerStatsMap[parts[0]] = { // parts[0] is uuid
                        uuid: parts[0],
                        name: parts[1],
                        kills: parseInt(parts[2], 10) || 0,
                        deaths: parseInt(parts[3], 10) || 0,
                        playtime: parseInt(parts[4], 10) || 0,
                        rank: parts[5].trim() || 'default'
                    };
                }
            }
        }
        
        let count = 0;
        for (const uuid in playerStatsMap) {
            const p = playerStatsMap[uuid];
            if (!p.name || p.name === '<none>') continue;
            
            const { error: err } = await supabase.from('players').update({
                minecraft_uuid: p.uuid,
                rank: p.rank,
                kills: p.kills,
                deaths: p.deaths,
                playtime: p.playtime,
                is_online: true,
                last_seen: new Date().toISOString()
            }).ilike('display_name', p.name);
            
            if (err) {
                console.error(`Failed to update stats for ${p.name}:`, err);
            } else {
                count++;
            }
        }
        
        if (count > 0) {
            console.log(`Synced leaderboard for ${count} players.`);
        }
        
        // Clear file to save disk space
        fs.writeFileSync(statsPath, '');
    } catch (error) {
        console.error('Error syncing leaderboard:', error);
    }
}

async function mainLoop() {
    await checkDonations();
    await syncServerStatus();
    await syncLeaderboard();
}

console.log('FableCraft Sync Bot (Donations, Status, Leaderboard) started...');
setInterval(mainLoop, 10000);
mainLoop();
