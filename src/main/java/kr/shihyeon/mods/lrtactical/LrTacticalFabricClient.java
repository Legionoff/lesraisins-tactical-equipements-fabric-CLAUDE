package kr.shihyeon.mods.lrtactical;

import cn.sh1rocu.tacz.api.event.InputEvent;
import cn.sh1rocu.simplebedrockmodel.api.event.RenderTickEvent;
import me.xjqsh.lrtactical.client.audio.DeafenState;
import me.xjqsh.lrtactical.client.event.LrTickAnimationEvent;
import me.xjqsh.lrtactical.client.init.ModEntitiesRender;
import me.xjqsh.lrtactical.client.input.MeleeAttackKeys;
import me.xjqsh.lrtactical.client.input.StuckUseRecovery;
import me.xjqsh.lrtactical.client.input.UsePressGate;
import me.xjqsh.lrtactical.client.tooltip.ClientConsumableTooltip;
import me.xjqsh.lrtactical.client.tooltip.ClientMeleeTooltip;
import me.xjqsh.lrtactical.client.tooltip.ClientThrowableTooltip;
import me.xjqsh.lrtactical.init.ModCapabilities;
import me.xjqsh.lrtactical.inventory.tooltip.ConsumableTooltip;
import me.xjqsh.lrtactical.inventory.tooltip.MeleeTooltip;
import me.xjqsh.lrtactical.inventory.tooltip.ThrowableTooltip;
import me.xjqsh.lrtactical.network.LrNetworkHandler;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.ClientTooltipComponentCallback;

/** Client entrypoint: everything TaCZFabricClient used to call into the bundled LR code. */
public class LrTacticalFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        // Must run before client item JSONs are decoded (lrtactical:dynamic_item / has_custom_display).
        ModEntitiesRender.registerItemModels();
        ModEntitiesRender.registerEntityRenderers();
        ModEntitiesRender.registerParticles();
        ModEntitiesRender.registerHudOverlays();
        // Must be registered through the same ResourceManagerHelper after TaCZ's own loaders;
        // the "tacz" dependency in fabric.mod.json guarantees that entrypoint order.
        ModEntitiesRender.registerReloadListeners();
        LrNetworkHandler.registerS2CPackets();

        ClientTooltipComponentCallback.EVENT.register(tooltip -> {
            if (tooltip instanceof ThrowableTooltip t) return new ClientThrowableTooltip(t);
            if (tooltip instanceof MeleeTooltip t) return new ClientMeleeTooltip(t);
            if (tooltip instanceof ConsumableTooltip t) return new ClientConsumableTooltip(t);
            return null;
        });

        InputEvent.MouseButton.Post.EVENT.register(MeleeAttackKeys::onMousePress);

        ClientTickEvents.END_CLIENT_TICK.register(DeafenState::tick);
        ClientTickEvents.START_CLIENT_TICK.register(client -> ModCapabilities.onClientPlayerTick(client.player));
        ClientTickEvents.START_CLIENT_TICK.register(LrTickAnimationEvent::tickAnimation);
        ClientTickEvents.END_CLIENT_TICK.register(LrTickAnimationEvent::tickAnimation);
        RenderTickEvent.EVENT.register(LrTickAnimationEvent::tickAnimation);
        ClientTickEvents.END_CLIENT_TICK.register(UsePressGate::onClientTick);
        ClientTickEvents.END_CLIENT_TICK.register(StuckUseRecovery::onClientTick);
    }
}
