package fmt.cerulean.mixin.compat.connector.present;

import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import fmt.cerulean.entity.PlasticSwimming;
import fmt.cerulean.registry.CeruleanFluids;
import fmt.cerulean.world.CeruleanDimensions;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.FluidState;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

@Mixin(Entity.class)
@Pseudo
public abstract class MixinEntity implements PlasticSwimming {
	private boolean cerulean$inPlastic = false;
	private boolean cerulean$inFakePlastic = false;

	@Shadow public abstract double getX();

	@Shadow public abstract double getZ();

	@Shadow public abstract World getWorld();

	@Inject(method = "doWaterSplashEffect", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;floor(D)I"), cancellable = true)
	public void cerulean(CallbackInfo ci) {
		if (!this.getWorld().getDimensionEntry().getKey().get().getValue().equals(CeruleanDimensions.SKIES)) {
			return;
		}

		if (cerulean$inPlastic || cerulean$inFakePlastic) {
			ci.cancel();
		}
	}

	@Inject(method = "updateFluidHeightAndDoFluidPushing(Lnet/minecraft/tags/TagKey;D)Z", at = @At("HEAD"))
	public void cerulean$resetPlasticState(TagKey<Fluid> tag, double speed, CallbackInfoReturnable<Boolean> cir, @Share("inWater") LocalBooleanRef cerulean$inWater) {
		if (FluidTags.WATER.equals(tag)) {
			cerulean$inPlastic = false;
			cerulean$inFakePlastic = false;
			cerulean$inWater.set(true);
		}
	}

	@Inject(method = "updateFluidHeightAndDoFluidPushing()V", at = @At(value = "INVOKE", target = "Ljava/lang/Math;max(DD)D"), locals = LocalCapture.CAPTURE_FAILHARD)
	public void cerulean$setPlasticState(CallbackInfo ci, @Local FluidState fluidState, @Share("inWater") LocalBooleanRef cerulean$inWater) {
		if (cerulean$inWater.get()) {
			Fluid fluid = fluidState.getFluid();
			if (fluid == CeruleanFluids.POLYETHYLENE) {
				cerulean$inPlastic = true;
			}

			if (fluid == CeruleanFluids.REALIZED_POLYETHYLENE || fluid == CeruleanFluids.REALIZED_POLYETHYLENE_FLOWING) {
				cerulean$inFakePlastic = true;
			}

			cerulean$inWater.set(false);
		}
	}

	@Inject(method = "onGround", at = @At("HEAD"), cancellable = true)
	public void cerulean$itemMovement(CallbackInfoReturnable<Boolean> cir) {
		if ((Object)this instanceof ItemEntity && cerulean$inPlastic) {
			cir.setReturnValue(false);
		}
	}

	@Override
	public boolean cerulean$isInPlastic() {
		return cerulean$inPlastic;
	}
}
