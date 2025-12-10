package com;

import com.mwu.MWU;
import com.utils.Settings;
import com.mwu.PortSetter;
import com.mwu.PublicDirSetter;

public class Server {
    public static void main(String[] args) {
        MWU mwu = new MWU();

        mwu.port().setPort(8080);
        mwu.dir().setPublicDirectory("public");

        try {
            mwu.start();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
