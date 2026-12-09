package com.quasound.state;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

public class ModState {
    public record ChatBubble(String sender, String message, long createdAtMs) {}
    public record GiftEvent(String sender, String giftName, int count, long createdAtMs) {}

    public final PlaybackState playback = new PlaybackState();
    public boolean layoutEditMode = false;
    public HudElementId selectedHudElement = HudElementId.TOP_BAR;

    public boolean tiktokConnected = false;
    public long viewerCount = 0L;
    public long likeCount = 0L;
    public String topTapUser = "None";
    public int topTapCount = 0;

    public final Deque<ChatBubble> chatQueue = new ArrayDeque<>();
    public final Deque<GiftEvent> giftQueue = new ArrayDeque<>();
    public final List<String> taskItems = new ArrayList<>(List.of(
        "Test Liquid Glass HUD",
        "Customize Molly Wardrobe",
        "Try TikTok Live Simulation"
    ));

    public String lastReaction = "IDLE";
    public long reactionUntilMs = 0L;
    public long trackChangedAtMs = 0L;

    public void triggerReaction(String reaction, long nowMs, long durationMs) {
        this.lastReaction = reaction;
        this.reactionUntilMs = nowMs + durationMs;
    }

    public void pushSimulatedLiveEvent(String sender, String chat, String gift, int giftCount, long nowMs) {
        viewerCount = Math.max(1L, viewerCount + 2L);
        likeCount += 15L;
        if (likeCount % 45L == 0L) {
            topTapUser = sender;
            topTapCount += 15;
        }
        if (chat != null && !chat.isBlank()) {
            chatQueue.addLast(new ChatBubble(sender, chat, nowMs));
            while (chatQueue.size() > 32) {
                chatQueue.pollFirst();
            }
        }
        if (gift != null && !gift.isBlank()) {
            giftQueue.addLast(new GiftEvent(sender, gift, Math.max(1, giftCount), nowMs));
            while (giftQueue.size() > 8) {
                giftQueue.pollFirst();
            }
            triggerReaction("GIFT: " + gift, nowMs, 3500L);
        }
    }
}
