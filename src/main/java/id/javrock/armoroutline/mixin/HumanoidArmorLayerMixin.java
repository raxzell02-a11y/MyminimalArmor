package id.javrock.armoroutline.mixin;

import id.javrock.armoroutline.MinimalArmorOutlineClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.OutlineVertexConsumerProvider;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexConsumers;
import net.minecraft.client.render.entity.feature.ArmorFeatureRenderer;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.equipment.trim.ArmorTrim;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ArmorFeatureRenderer.class)
public abstract class HumanoidArmorLayerMixin<T extends LivingEntity, M extends BipedEntityModel<T>, A extends BipedEntityModel<T>> {

    @Unique
    private boolean javrock$shouldGlowAndOutline = false;

    @Unique
    private int javrock$outlineColor = 0x00D2FF;

    @Inject(
            method = "renderArmor",
            at = @At("HEAD")
    )
    private void checkArmorEnchantAndTrim(
            MatrixStack matrices,
            VertexConsumerProvider vertexConsumers,
            ItemStack stack,
            EquipmentSlot slot,
            int light,
            A armorModel,
            CallbackInfo ci
    ) {
        javrock$shouldGlowAndOutline = false;

        if (!MinimalArmorOutlineClient.outlineEnabled || stack.isEmpty()) {
            return;
        }

        boolean hasEnchant = stack.hasEnchantments();
        ArmorTrim trim = stack.get(DataComponentTypes.TRIM);

        if (hasEnchant && trim != null) {
            javrock$shouldGlowAndOutline = true;
            javrock$outlineColor = resolveTrimColor(trim);
        }
    }

    @ModifyVariable(
            method = "renderArmor",
            at = @At("HEAD"),
            argsOnly = true,
            index = 5
    )
    private int modifyArmorLight(int originalLight) {
        return javrock$shouldGlowAndOutline ? LightmapTextureManager.MAX_LIGHT_COORDINATE : originalLight;
    }

    @ModifyVariable(
            method = "renderArmor",
            at = @At("HEAD"),
            argsOnly = true,
            index = 2
    )
    private VertexConsumerProvider injectOutlineBuffer(VertexConsumerProvider originalProvider) {
        if (!javrock$shouldGlowAndOutline) {
            return originalProvider;
        }

        OutlineVertexConsumerProvider outlineProvider = MinecraftClient.getInstance()
                .getBufferBuilders()
                .getOutlineVertexConsumers();

        int r = (javrock$outlineColor >> 16) & 0xFF;
        int g = (javrock$outlineColor >> 8) & 0xFF;
        int b = javrock$outlineColor & 0xFF;
        outlineProvider.setColor(r, g, b, 255);

        return layer -> {
            var baseConsumer = originalProvider.getBuffer(layer);
            var outlineConsumer = outlineProvider.getBuffer(layer);
            return VertexConsumers.union(outlineConsumer, baseConsumer);
        };
    }

    @Unique
    private int resolveTrimColor(ArmorTrim trim) {
        String materialId = trim.material().getIdAsString();
        if (materialId.contains("gold")) return 0xFFD700;
        if (materialId.contains("diamond")) return 0x00FFFF;
        if (materialId.contains("emerald")) return 0x50C878;
        if (materialId.contains("redstone")) return 0xFF3333;
        if (materialId.contains("lapis")) return 0x3366FF;
        if (materialId.contains("amethyst")) return 0xBF40BF;
        if (materialId.contains("copper")) return 0xE87A3E;
        if (materialId.contains("netherite")) return 0x8A7F8D;
        if (materialId.contains("quartz")) return 0xFFFFFF;
        if (materialId.contains("resin")) return 0xFF8C00;
        return 0x00D2FF;
    }
}
