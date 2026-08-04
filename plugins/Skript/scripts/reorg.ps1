$base = "C:\Users\user\Desktop\Fable Folders\FableCraft - MC Server 1.21.11\plugins\Skript\scripts"

function Make-File($path) {
    $full = Join-Path $base $path
    $dir = Split-Path $full
    if (-not (Test-Path $dir)) { New-Item -ItemType Directory -Force -Path $dir | Out-Null }
    if (-not (Test-Path $full)) { New-Item -ItemType File -Force -Path $full | Out-Null }
}

function Move-SkriptFile($src, $dst) {
    $srcFull = Join-Path $base $src
    $dstFull = Join-Path $base $dst
    if (Test-Path $srcFull) {
        $dstDir = Split-Path $dstFull
        if (-not (Test-Path $dstDir)) { New-Item -ItemType Directory -Force -Path $dstDir | Out-Null }
        Move-Item -Path $srcFull -Destination $dstFull -Force
    }
}

Write-Output "Moving files..."
Move-SkriptFile "system\player_data.sk" "system\player_data\player_data.sk"
Move-SkriptFile "system\cooldown.sk" "system\cooldowns\cooldown_core.sk"
Move-SkriptFile "system\ui.sk" "system\ui\actionbar.sk"
Move-SkriptFile "system\damage.sk" "system\damage\damage_core.sk"
Move-SkriptFile "system\core\structure_checker.sk" "system\structures\structure_checker.sk"
Move-SkriptFile "totems\fire_totem.sk" "system\structures\fire_totem.sk"
Move-SkriptFile "totems\ice_totem.sk" "system\structures\ice_totem.sk"
Move-SkriptFile "totems\thunder_totem.sk" "system\structures\thunder_totem.sk"
Move-SkriptFile "totems\sculk_totem.sk" "system\structures\sculk_totem.sk"
Move-SkriptFile "totems\sculk_armor_ritual.sk" "system\structures\sculk_armor_ritual.sk"

Move-SkriptFile "Fire\mana.sk" "system\mana\flame_mana.sk"
Move-SkriptFile "Water\mana.sk" "system\mana\frost_mana.sk"
Move-SkriptFile "Thunder\mana.sk" "system\mana\static_charge.sk"
Move-SkriptFile "Sculk\mana.sk" "system\mana\sculk_energy.sk"

Move-SkriptFile "Water\core.sk" "Ice\core.sk"

Write-Output "Creating new empty files..."
$newFiles = @(
    "system\player_data\element_data.sk",
    "system\player_data\armor_data.sk",
    "system\player_data\cooldown_data.sk",
    "system\armor\armor_checker.sk",
    "system\armor\armor_awakened.sk",
    "system\armor\armor_cooldown.sk",
    "system\armor\fire_armor.sk",
    "system\armor\ice_armor.sk",
    "system\armor\thunder_armor.sk",
    "system\armor\sculk_armor.sk",
    "system\awakening\awakening_core.sk",
    "system\awakening\fire_awakening.sk",
    "system\awakening\ice_awakening.sk",
    "system\awakening\thunder_awakening.sk",
    "system\awakening\sculk_awakening.sk",
    "system\structures\structure_checker.sk",
    "system\structures\fire_totem.sk",
    "system\structures\ice_totem.sk",
    "system\structures\thunder_totem.sk",
    "system\structures\sculk_totem.sk",
    "system\abilities\ability_core.sk",
    "system\abilities\ability_checker.sk",
    "system\abilities\mana_checker.sk",
    "system\abilities\cooldown_checker.sk",
    "system\cooldowns\cooldown_core.sk",
    "system\cooldowns\fire_cooldowns.sk",
    "system\cooldowns\ice_cooldowns.sk",
    "system\cooldowns\thunder_cooldowns.sk",
    "system\cooldowns\sculk_cooldowns.sk",
    "system\weapons\weapon_core.sk",
    "system\weapons\ice_mace.sk",
    "system\weapons\fire_spear.sk",
    "system\weapons\thunder_trident.sk",
    "system\weapons\sculk_scythe.sk",
    "system\ui\actionbar.sk",
    "system\ui\bossbars.sk",
    "system\ui\titles.sk",
    "system\ui\sounds.sk",
    "system\mana\mana_core.sk",
    "system\mana\frost_mana.sk",
    "system\mana\flame_mana.sk",
    "system\mana\static_charge.sk",
    "system\mana\sculk_energy.sk",
    "system\damage\damage_core.sk",
    "system\damage\immunity.sk",
    "system\damage\resistance.sk",
    "system\utils\particles.sk",
    "system\utils\sounds.sk",
    "system\utils\locations.sk",
    "system\utils\math.sk",
    "Fire\abilities\flamethrower.sk",
    "Fire\abilities\fire_burst.sk",
    "Fire\abilities\burning.sk",
    "Fire\abilities\fire_wall.sk",
    "Fire\ultimate\phoenix_awakening.sk",
    "Fire\passives\flame_protection.sk",
    "Fire\passives\high_temperature.sk",
    "Fire\core.sk",
    "Ice\abilities\frost_aura.sk",
    "Ice\abilities\wind_burst.sk",
    "Ice\abilities\hail.sk",
    "Ice\abilities\ice_spike.sk",
    "Ice\ultimate\absolute_zero.sk",
    "Ice\passives\frost_walker.sk",
    "Ice\passives\frost_protection.sk",
    "Ice\passives\icy_breeze.sk",
    "Ice\core.sk",
    "Thunder\abilities\charged_strike.sk",
    "Thunder\abilities\energy_shield.sk",
    "Thunder\abilities\flash.sk",
    "Thunder\abilities\lightning_speed.sk",
    "Thunder\ultimate\heavenly_judgement.sk",
    "Thunder\passives\lightning_rod.sk",
    "Thunder\passives\lightning_protection.sk",
    "Thunder\core.sk",
    "Sculk\abilities\reinforcements.sk",
    "Sculk\abilities\environment_help.sk",
    "Sculk\abilities\sonic_boom.sk",
    "Sculk\abilities\shockwave.sk",
    "Sculk\ultimate\hunt.sk",
    "Sculk\passives\among_strangers.sk",
    "Sculk\passives\sculk_protection.sk",
    "Sculk\core.sk"
)

foreach ($f in $newFiles) {
    Make-File $f
}

Write-Output "Cleaning up empty directories..."
$dirs = @("totems", "Water")
foreach ($d in $dirs) {
    $full = Join-Path $base $d
    if (Test-Path $full) {
        $files = Get-ChildItem -Path $full -File -Recurse
        if ($files.Count -eq 0) { Remove-Item -Path $full -Recurse -Force }
    }
}

Write-Output "Done"
