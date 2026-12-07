package com.luishugomod01.ruleta;

public interface CampeonCaosAccessor {
    byte ruleta$getCampeonTier();
    void ruleta$setCampeonTier(byte tier);
    boolean ruleta$isDoradoRevivido();
    void ruleta$setDoradoRevivido(boolean revivido);
    long ruleta$getFaseIntangibleHastaTick();
    void ruleta$setFaseIntangibleHastaTick(long tick);
    long ruleta$getUltimoHabilidadCampeonTick();
    void ruleta$setUltimoHabilidadCampeonTick(long tick);
}
