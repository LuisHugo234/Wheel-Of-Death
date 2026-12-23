package com.luishugomod01.client.mixin;

import com.luishugomod01.client.vidas.VidasRenderStateAccessor;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(AvatarRenderState.class)
public class AvatarRenderStateMixin implements VidasRenderStateAccessor {
    @Unique
    private Component ruleta$vidasComponent;

    @Unique
    private boolean ruleta$hiddenByRitual;

    @Unique
    private boolean ruleta$hasMountedParasito;

    @Unique
    private boolean ruleta$paginasSquashed;

    @Unique
    private int ruleta$lugoDiceRaisedFlag;

    @Unique
    private float ruleta$lugoDiceRaiseProgress;

    @Override
    public Component ruleta$getVidasComponent() {
        return this.ruleta$vidasComponent;
    }

    @Override
    public void ruleta$setVidasComponent(Component component) {
        this.ruleta$vidasComponent = component;
    }

    @Override
    public boolean ruleta$isHiddenByRitual() {
        return this.ruleta$hiddenByRitual;
    }

    @Override
    public void ruleta$setHiddenByRitual(boolean hidden) {
        this.ruleta$hiddenByRitual = hidden;
    }

    @Override
    public boolean ruleta$hasMountedParasito() {
        return this.ruleta$hasMountedParasito;
    }

    @Override
    public void ruleta$setHasMountedParasito(boolean mounted) {
        this.ruleta$hasMountedParasito = mounted;
    }

    @Override
    public boolean ruleta$isPaginasSquashed() {
        return this.ruleta$paginasSquashed;
    }

    @Override
    public void ruleta$setPaginasSquashed(boolean squashed) {
        this.ruleta$paginasSquashed = squashed;
    }

    @Override
    public int ruleta$getLugoDiceRaisedFlag() {
        return this.ruleta$lugoDiceRaisedFlag;
    }

    @Override
    public void ruleta$setLugoDiceRaisedFlag(int flag) {
        this.ruleta$lugoDiceRaisedFlag = flag;
    }

    @Override
    public float ruleta$getLugoDiceRaiseProgress() {
        return this.ruleta$lugoDiceRaiseProgress;
    }

    @Override
    public void ruleta$setLugoDiceRaiseProgress(float progress) {
        this.ruleta$lugoDiceRaiseProgress = progress;
    }
}
