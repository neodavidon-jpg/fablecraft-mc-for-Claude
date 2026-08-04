package ru.fablecraft.connector.db;

import ru.fablecraft.connector.util.CodeGenerator;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;

public class PlayerRepository {

    private final DatabaseManager dbManager;

    public PlayerRepository(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    public void upsertPlayer(UUID uuid, String username, String skinTextureId, String launcher) {
        String updateSql = "UPDATE public.players SET minecraft_uuid = ?, is_online = true, skin_texture_id = ?, launcher = ? WHERE username = ?";
        String insertSql = "INSERT INTO public.players (minecraft_uuid, username, is_online, skin_texture_id, launcher) VALUES (?, ?, true, ?, ?)";

        dbManager.getConnection().ifPresent(conn -> {
            try {
                int updatedRows;
                try (PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
                    updateStmt.setObject(1, uuid);
                    updateStmt.setString(2, skinTextureId);
                    updateStmt.setString(3, launcher);
                    updateStmt.setString(4, username);
                    updatedRows = updateStmt.executeUpdate();
                }
                
                if (updatedRows == 0) {
                    try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                        insertStmt.setObject(1, uuid);
                        insertStmt.setString(2, username);
                        insertStmt.setString(3, skinTextureId);
                        insertStmt.setString(4, launcher);
                        insertStmt.executeUpdate();
                    }
                }
            } catch (SQLException e) {
                e.printStackTrace();
            } finally {
                closeQuietly(conn);
            }
        });
    }

    public void setOffline(UUID minecraftUuid) {
        String sql = "UPDATE public.players SET is_online = false WHERE minecraft_uuid = ?";
        
        dbManager.getConnection().ifPresent(conn -> {
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setObject(1, minecraftUuid);
                stmt.executeUpdate();
            } catch (SQLException e) {
                e.printStackTrace();
            } finally {
                closeQuietly(conn);
            }
        });
    }

    public Optional<String> generateLinkCode(UUID minecraftUuid) {
        String code = CodeGenerator.generateCode(6);
        String sql = "UPDATE public.players SET link_code = ?, link_code_expires_at = NOW() + interval '10 min' " +
                     "WHERE minecraft_uuid = ?";
                     
        return dbManager.getConnection().map(conn -> {
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, code);
                stmt.setObject(2, minecraftUuid);
                int rows = stmt.executeUpdate();
                return rows > 0 ? code : null;
            } catch (SQLException e) {
                e.printStackTrace();
                return null;
            } finally {
                closeQuietly(conn);
            }
        });
    }

    public List<PendingAction> claimPendingActions(UUID playerUuid) {
        List<PendingAction> actions = new ArrayList<>();
        String sql = "UPDATE public.pending_actions SET status = 'processing', claimed_at = NOW() " +
                     "WHERE id IN (SELECT id FROM public.pending_actions WHERE player_id = ? AND status = 'pending' FOR UPDATE SKIP LOCKED) " +
                     "RETURNING id, action_type, payload";
                     
        dbManager.getConnection().ifPresent(conn -> {
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setObject(1, playerUuid);
                try (ResultSet rs = stmt.executeQuery()) {
                    JSONParser parser = new JSONParser();
                    while (rs.next()) {
                        UUID id = (UUID) rs.getObject("id");
                        String type = rs.getString("action_type");
                        JSONObject payload = (JSONObject) parser.parse(rs.getString("payload"));
                        actions.add(new PendingAction(id, type, payload));
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                closeQuietly(conn);
            }
        });
        return actions;
    }

    public void markActionStatus(UUID actionId, String status, String errorReason) {
        String sql = "UPDATE public.pending_actions SET status = ?::action_status, processed_at = NOW(), error_reason = ? WHERE id = ?";
        dbManager.getConnection().ifPresent(conn -> {
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, status);
                stmt.setString(2, errorReason);
                stmt.setObject(3, actionId);
                stmt.executeUpdate();
            } catch (SQLException e) {
                e.printStackTrace();
            } finally {
                closeQuietly(conn);
            }
        });
    }

    public static class PendingAction {
        public final UUID id;
        public final String actionType;
        public final JSONObject payload;
        
        public PendingAction(UUID id, String actionType, JSONObject payload) {
            this.id = id;
            this.actionType = actionType;
            this.payload = payload;
        }
    }

    private void closeQuietly(Connection conn) {
        try {
            if (conn != null && !conn.isClosed()) {
                conn.close();
            }
        } catch (SQLException ignored) {}
    }
}
