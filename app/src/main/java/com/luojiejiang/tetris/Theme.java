package com.luojiejiang.tetris;

/** 主题与方块配色。 */
public class Theme {
    public final String id;
    public final int bg, surface, board, grid, accent, accent2, text, subtext, gold, danger, combo, button, buttonText;

    private Theme(String id, int bg, int surface, int board, int grid, int accent, int accent2,
                  int text, int subtext, int gold, int danger, int combo, int button, int buttonText) {
        this.id = id;
        this.bg = bg;
        this.surface = surface;
        this.board = board;
        this.grid = grid;
        this.accent = accent;
        this.accent2 = accent2;
        this.text = text;
        this.subtext = subtext;
        this.gold = gold;
        this.danger = danger;
        this.combo = combo;
        this.button = button;
        this.buttonText = buttonText;
    }

    public static Theme of(String id) {
        if (id == null) id = "theme_dark";
        switch (id) {
            case "theme_star":
                return new Theme(id, 0xFF0A1230, 0xFF14204A, 0xFF060C22, 0xFF1C2B5A,
                        0xFF4D7CFE, 0xFF2F5BD8, 0xFFF2F7FF, 0xFFA9BCE8, 0xFFFFD86B, 0xFFFF5470, 0xFFFF8A3D,
                        0xFF22346E, 0xFFFFFFFF);
            case "theme_forest":
                return new Theme(id, 0xFF10261C, 0xFF1A3829, 0xFF0A1A12, 0xFF1F4632,
                        0xFF3FA76A, 0xFF2A7A4B, 0xFFF0FFF6, 0xFFA8C9B4, 0xFFFFD166, 0xFFFF6B6B, 0xFFFF9F1C,
                        0xFF23503A, 0xFFFFFFFF);
            case "theme_sakura":
                return new Theme(id, 0xFFF9EFF3, 0xFFFFFFFF, 0xFFFFF6FA, 0xFFF3DCE6,
                        0xFFE86A9A, 0xFFC94A7C, 0xFF3A2A31, 0xFF8A6B77, 0xFFD9A400, 0xFFE53935, 0xFFEF6C00,
                        0xFFF6C7DA, 0xFF3A2A31);
            case "theme_cyber":
                return new Theme(id, 0xFF0D0221, 0xFF1A0B3B, 0xFF05010F, 0xFF2A1460,
                        0xFFFF2E88, 0xFF00E5FF, 0xFFE8F7FF, 0xFFB388FF, 0xFFFFEA00, 0xFFFF1744, 0xFFFF9100,
                        0xFF2A1A5E, 0xFFFFFFFF);
            case "theme_ocean":
                return new Theme(id, 0xFF062338, 0xFF0B3554, 0xFF031A2B, 0xFF124566,
                        0xFF1FA2D6, 0xFF1582AD, 0xFFE6F7FF, 0xFF9CCBE0, 0xFFFFD166, 0xFFFF5A5F, 0xFFFF9F1C,
                        0xFF0F4468, 0xFFFFFFFF);
            case "theme_dark":
            default:
                return new Theme("theme_dark", 0xFF1A1A2E, 0xFF23233D, 0xFF0F0F1A, 0xFF2A2A3E,
                        0xFF4A90D9, 0xFF357ABD, 0xFFFFFFFF, 0xFFB8B8D0, 0xFFFFD700, 0xFFFF4444, 0xFFFF6600,
                        0xFF3A3A5A, 0xFFFFFFFF);
        }
    }

    public static final int[] CLASSIC = {0, 0xFF00F0F0, 0xFFF0F000, 0xFFA000F0, 0xFF00F000, 0xFFF00000, 0xFF0000F0, 0xFFF0A000};
    public static final int[] NEON = {0, 0xFF33FFFF, 0xFFFFFF33, 0xFFD14BFF, 0xFF33FF66, 0xFFFF3B3B, 0xFF3B7BFF, 0xFFFFC04D};
    public static final int[] CANDY = {0, 0xFF8FE3E8, 0xFFF7E98E, 0xFFD9A7E8, 0xFF9EE8B0, 0xFFF3A0A0, 0xFF9FB8F0, 0xFFF7C48C};
    public static final int[] GOLD = {0, 0xFFFFE082, 0xFFFFD54F, 0xFFD9A400, 0xFFF2C14E, 0xFFE08E0B, 0xFFC9A227, 0xFFFFB300};
    public static final int[] DARK = {0, 0xFF2F7F7F, 0xFF8A8A2F, 0xFF6A3F8F, 0xFF2F7F3F, 0xFF8F3F3F, 0xFF3F4F9F, 0xFF9F6F3F};
    public static final int[] RAINBOW = {0, 0xFFFF0000, 0xFFFF7F00, 0xFFFFFF00, 0xFF00FF00, 0xFF00FFFF, 0xFF0000FF, 0xFF8B00FF};
    public static final int[] CRYSTAL = {0, 0xFF99FFFF, 0xFFFFFF99, 0xFFE0B0FF, 0xFF99FFB3, 0xFFFFB3B3, 0xFFB3C6FF, 0xFFFFD699};
    public static final int[] PIXEL = {0, 0xFF4FC3F7, 0xFFFFF176, 0xFFBA68C8, 0xFF81C784, 0xFFE57373, 0xFF7986CB, 0xFFFFB74D};
    public static final int[] COLORBLIND = {0, 0xFF0072B2, 0xFFF0E442, 0xFFCC79A7, 0xFF009E73, 0xFFD55E00, 0xFF56B4E9, 0xFFE69F00};

    public static int[] palette(String skin) {
        if ("skin_neon".equals(skin)) return NEON;
        if ("skin_candy".equals(skin)) return CANDY;
        if ("skin_gold".equals(skin)) return GOLD;
        if ("skin_dark".equals(skin)) return DARK;
        if ("skin_rainbow".equals(skin)) return RAINBOW;
        if ("skin_crystal".equals(skin)) return CRYSTAL;
        if ("skin_pixel".equals(skin)) return PIXEL;
        return CLASSIC;
    }

    public static int pieceColor(String skin, boolean colorblind, int type) {
        if (colorblind) return COLORBLIND[Math.max(1, Math.min(7, type))];
        int[] p = palette(skin);
        return p[Math.max(1, Math.min(7, type))];
    }
}
