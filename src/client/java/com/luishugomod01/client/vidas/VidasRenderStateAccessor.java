package com.luishugomod01.client.vidas;

import net.minecraft.network.chat.Component;

public interface VidasRenderStateAccessor {
    Component ruleta$getVidasComponent();
    void ruleta$setVidasComponent(Component component);
    boolean ruleta$isHiddenByRitual();
    void ruleta$setHiddenByRitual(boolean hidden);
    boolean ruleta$hasMountedParasito();
    void ruleta$setHasMountedParasito(boolean mounted);
    boolean ruleta$isPaginasSquashed();
    void ruleta$setPaginasSquashed(boolean squashed);
    int ruleta$getLugoDiceRaisedFlag();
    void ruleta$setLugoDiceRaisedFlag(int flag);
    float ruleta$getLugoDiceRaiseProgress();
    void ruleta$setLugoDiceRaiseProgress(float progress);
}
