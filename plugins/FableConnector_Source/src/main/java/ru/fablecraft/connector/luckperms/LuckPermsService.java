package ru.fablecraft.connector.luckperms;

import net.luckperms.api.LuckPerms;
import net.luckperms.api.LuckPermsProvider;

import net.luckperms.api.node.Node;


import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public class LuckPermsService {

    private final LuckPerms api;

    public LuckPermsService() {
        this.api = LuckPermsProvider.get();
    }

    public CompletableFuture<Boolean> grantRank(UUID playerUuid, String rankId) {
        return api.getUserManager().loadUser(playerUuid).thenApplyAsync(user -> {
            if (user == null) return false;

            // [v4-FIX-3] Idempotency: check if node already exists to prevent duplicates
            boolean hasNode = user.getNodes().stream()
                    .anyMatch(n -> n.getKey().equals("group." + rankId));

            if (!hasNode) {
                Node node = Node.builder("group." + rankId).build();
                user.data().add(node);
                api.getUserManager().saveUser(user);
            }
            return true;
        });
    }

    public CompletableFuture<Boolean> revokeRank(UUID playerUuid, String rankId) {
        return api.getUserManager().loadUser(playerUuid).thenApplyAsync(user -> {
            if (user == null) return false;

            Node node = Node.builder("group." + rankId).build();
            user.data().remove(node);
            api.getUserManager().saveUser(user);
            return true;
        });
    }
}
