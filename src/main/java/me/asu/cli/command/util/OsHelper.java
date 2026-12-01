package me.asu.cli.command.util;

import java.io.File;
import java.net.URISyntaxException;

/**
 * Created by suk on 2019/6/3.
 */
public class OsHelper {
    public static String getMyDIR(){
        try {
            File location = new File(OsHelper.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            return (location.isDirectory() ? location : location.getParentFile()).getAbsolutePath();
        } catch (URISyntaxException e) {
            throw new IllegalStateException(e);
        }
    }

    public static void main(String[] args) {
        System.out.println(OsHelper.getMyDIR());
    }
}
