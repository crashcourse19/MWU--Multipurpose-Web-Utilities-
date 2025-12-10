package com.mwu;

public class PublicDirSetter {
    private MWU mwu;

    public PublicDirSetter(MWU mwu) {
        this.mwu = mwu;
    }

    public String setPublicDirectory(String dir) {
        mwu.setPublicDirInternal(dir);
        return dir;
    }
}
