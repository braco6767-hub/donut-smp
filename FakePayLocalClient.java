package com.example.fakepay;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;

public class FakePayLocalClient implements ClientModInitializer {
    private static BigDecimal fakeBalance = BigDecimal.ZERO;
    private static String lastAction = "";
    private static int actionTicks = 0;

    @Override
    public void onInitializeClient() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            dispatcher.register(ClientCommandManager.literal("pay")
                .then(ClientCommandManager.argument("player", StringArgumentType.word())
                .then(ClientCommandManager.argument("amount", StringArgumentType.word())
                .executes(ctx -> {
                    String player = StringArgumentType.getString(ctx, "player");
                    String amountText = StringArgumentType.getString(ctx, "amount");
                    BigDecimal amount = parseAmount(amountText);
                    if (amount == null || amount.signum() <= 0) {
                        ctx.getSource().sendError(Text.literal("Use: /pay <player> <amount> (e.g. 1B, 25M, 500K)"));
                        return 0;
                    }

                    // This is deliberately local-only. It does not send /pay to the server.
                    lastAction = "You paid " + player + " " + formatMoney(amount);
                    actionTicks = 60;
                    ctx.getSource().sendFeedback(Text.literal(lastAction)
                        .formatted(Formatting.WHITE));
                    return 1;
                }))));
            dispatcher.register(ClientCommandManager.literal("fakebalance")
                .then(ClientCommandManager.argument("amount", StringArgumentType.word())
                .executes(ctx -> {
                    BigDecimal amount = parseAmount(StringArgumentType.getString(ctx, "amount"));
                    if (amount == null || amount.signum() < 0) {
                        ctx.getSource().sendError(Text.literal("Use: /fakebalance <amount>, e.g. 1B"));
                        return 0;
                    }
                    fakeBalance = amount;
                    ctx.getSource().sendFeedback(Text.literal("Local fake balance: " + formatMoney(fakeBalance))
                        .formatted(Formatting.GREEN));
                    return 1;
                })));
            dispatcher.register(ClientCommandManager.literal("fakebal")
                .executes(ctx -> {
                    ctx.getSource().sendFeedback(Text.literal("Local fake balance: " + formatMoney(fakeBalance))
                        .formatted(Formatting.GREEN));
                    return 1;
                }));
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (actionTicks > 0) actionTicks--;
        });

        // No server messages are altered. This mod only adds its own local feedback.
    }

    private static BigDecimal parseAmount(String raw) {
        try {
            String s = raw.toUpperCase(Locale.ROOT).replace(",", "").replace("$", "");
            BigDecimal multiplier = BigDecimal.ONE;
            if (s.endsWith("K")) { multiplier = new BigDecimal("1000"); s = s.substring(0, s.length()-1); }
            else if (s.endsWith("M")) { multiplier = new BigDecimal("1000000"); s = s.substring(0, s.length()-1); }
            else if (s.endsWith("B")) { multiplier = new BigDecimal("1000000000"); s = s.substring(0, s.length()-1); }
            return new BigDecimal(s).multiply(multiplier);
        } catch (Exception ignored) {
            return null;
        }
    }

    private static String formatMoney(BigDecimal amount) {
        BigDecimal abs = amount.abs();
        if (abs.compareTo(new BigDecimal("1000000000")) >= 0)
            return "$" + amount.divide(new BigDecimal("1000000000"), 2, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString() + "B";
        if (abs.compareTo(new BigDecimal("1000000")) >= 0)
            return "$" + amount.divide(new BigDecimal("1000000"), 2, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString() + "M";
        if (abs.compareTo(new BigDecimal("1000")) >= 0)
            return "$" + amount.divide(new BigDecimal("1000"), 2, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString() + "K";
        return "$" + amount.stripTrailingZeros().toPlainString();
    }
}
