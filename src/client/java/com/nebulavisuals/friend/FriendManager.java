package com.nebulavisuals.friend;

import com.nebulavisuals.config.VisualSettings;
import java.util.Collections;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

public class FriendManager {
    private static final Set<String> FRIENDS = new HashSet<>();

    public static boolean addFriend(String name) {
        if (name == null || name.isBlank()) {
            return false;
        }
        return FRIENDS.add(name.trim().toLowerCase(Locale.ROOT));
    }

    public static boolean removeFriend(String name) {
        if (name == null) {
            return false;
        }
        return FRIENDS.remove(name.trim().toLowerCase(Locale.ROOT));
    }

    public static boolean isFriend(String name) {
        if (name == null || !VisualSettings.friendHitboxesEnabled) {
            return false;
        }
        return FRIENDS.contains(name.trim().toLowerCase(Locale.ROOT));
    }

    public static Set<String> getFriends() {
        return Collections.unmodifiableSet(FRIENDS);
    }

    public static int getFriendHitboxColor() {
        return VisualSettings.friendHitboxColor;
    }

    public static void setFriendHitboxColor(int color) {
        VisualSettings.friendHitboxColor = color;
    }
}
