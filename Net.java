package dev.zeyn.souls;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public final class Net {
    public record OpenRequest() implements CustomPacketPayload {
        public static final Type<OpenRequest> TYPE = new Type<>(ZeynSouls.id("open_request"));
        public static final StreamCodec<RegistryFriendlyByteBuf, OpenRequest> CODEC = StreamCodec.unit(new OpenRequest());
        @Override public Type<OpenRequest> type() { return TYPE; }
    }

    public record Buy(int session, int seq, String entry, int quantity) implements CustomPacketPayload {
        public static final Type<Buy> TYPE = new Type<>(ZeynSouls.id("buy"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Buy> CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Buy::session, ByteBufCodecs.VAR_INT, Buy::seq,
                ByteBufCodecs.STRING_UTF8, Buy::entry, ByteBufCodecs.VAR_INT, Buy::quantity, Buy::new);
        @Override public Type<Buy> type() { return TYPE; }
    }

    public record OpenShop(int balance, int session) implements CustomPacketPayload {
        public static final Type<OpenShop> TYPE = new Type<>(ZeynSouls.id("open_shop"));
        public static final StreamCodec<RegistryFriendlyByteBuf, OpenShop> CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, OpenShop::balance, ByteBufCodecs.VAR_INT, OpenShop::session, OpenShop::new);
        @Override public Type<OpenShop> type() { return TYPE; }
    }

    public record BuyResult(int balance, boolean ok, String message) implements CustomPacketPayload {
        public static final Type<BuyResult> TYPE = new Type<>(ZeynSouls.id("buy_result"));
        public static final StreamCodec<RegistryFriendlyByteBuf, BuyResult> CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, BuyResult::balance, ByteBufCodecs.BOOL, BuyResult::ok,
                ByteBufCodecs.STRING_UTF8, BuyResult::message, BuyResult::new);
        @Override public Type<BuyResult> type() { return TYPE; }
    }

    public record SoulSync(int balance, boolean earned) implements CustomPacketPayload {
        public static final Type<SoulSync> TYPE = new Type<>(ZeynSouls.id("soul_sync"));
        public static final StreamCodec<RegistryFriendlyByteBuf, SoulSync> CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, SoulSync::balance, ByteBufCodecs.BOOL, SoulSync::earned, SoulSync::new);
        @Override public Type<SoulSync> type() { return TYPE; }
    }

    static void init() {
        PayloadTypeRegistry.serverboundPlay().register(OpenRequest.TYPE, OpenRequest.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(Buy.TYPE, Buy.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(OpenShop.TYPE, OpenShop.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(BuyResult.TYPE, BuyResult.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(SoulSync.TYPE, SoulSync.CODEC);
    }
}
