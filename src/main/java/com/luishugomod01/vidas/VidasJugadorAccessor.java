package com.luishugomod01.vidas;

import net.minecraft.network.chat.Component;

public interface VidasJugadorAccessor {
    int ruleta$getVidas();
    void ruleta$setVidas(int vidas);
    boolean ruleta$isVidasInicializadas();
    void ruleta$setVidasInicializadas(boolean inicializadas);
    Component ruleta$getUltimoMensajeMuerte();
    void ruleta$setMensajeMuerteOverride(Component msg);
}
