package cl.pulso.app;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;

/** Single source of appearance preferences and semantic colors. */
final class Appearance {
    static final String SYSTEM="system", LIGHT="light", DARK="dark";
    static final String PULSO="pulso", TALDEV="taldev";
    final String themeMode, colorPalette;
    final boolean dark;
    final int background, surface, accent, text, muted, border, error, success, onAccent;

    Appearance(Context context) {
        SharedPreferences p=context.getSharedPreferences("appearance_settings",Context.MODE_PRIVATE);
        String mode=p.getString("themeMode",SYSTEM);
        String palette=p.getString("colorPalette",PULSO);
        // Migrate only the legacy explicit mode, retaining automatic as the new default.
        if(!p.contains("themeMode")) {
            String legacy=context.getPreferences(Context.MODE_PRIVATE).getString("appearance",SYSTEM);
            if(LIGHT.equals(legacy)||DARK.equals(legacy)) mode=legacy;
            p.edit().putString("themeMode",mode).putString("colorPalette",palette).apply();
        }
        themeMode=validMode(mode)?mode:SYSTEM;
        colorPalette=TALDEV.equals(palette)?TALDEV:PULSO;
        dark=DARK.equals(themeMode)||(SYSTEM.equals(themeMode)&&(context.getResources().getConfiguration().uiMode&Configuration.UI_MODE_NIGHT_MASK)==Configuration.UI_MODE_NIGHT_YES);
        boolean corporate=TALDEV.equals(colorPalette);
        background=dark?(corporate?0xFF061B36:0xFF102C32):(corporate?0xFFF2F6FB:0xFFF4F7F8);
        surface=dark?(corporate?0xFF0B315D:0xFF16424A):0xFFFFFFFF;
        accent=dark?(corporate?0xFF42B8FF:0xFF5EEAD4):(corporate?0xFF087FD5:0xFF087D70);
        text=dark?0xFFF5F9FC:(corporate?0xFF08254A:0xFF0B3D4A);
        muted=dark?(corporate?0xFFB7CCE1:0xFFB7CDD0):(corporate?0xFF52677D:0xFF52676D);
        border=dark?(corporate?0xFF496784:0xFF4B6C70):(corporate?0xFFCAD7E5:0xFFD2DFE2);
        error=dark?0xFFFF8A91:0xFFB32635;
        success=dark?0xFF6EE7B7:0xFF087347;
        onAccent=dark?(corporate?0xFF061B36:0xFF102C32):0xFFFFFFFF;
    }
    private static boolean validMode(String mode){return SYSTEM.equals(mode)||LIGHT.equals(mode)||DARK.equals(mode);}
    static void setMode(Context c,String mode){if(!validMode(mode))throw new IllegalArgumentException("mode");c.getSharedPreferences("appearance_settings",Context.MODE_PRIVATE).edit().putString("themeMode",mode).apply();}
    static void setPalette(Context c,String palette){if(!PULSO.equals(palette)&&!TALDEV.equals(palette))throw new IllegalArgumentException("palette");c.getSharedPreferences("appearance_settings",Context.MODE_PRIVATE).edit().putString("colorPalette",palette).apply();}
}
