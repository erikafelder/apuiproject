package cz.osu.audio.model;

public enum SoundCategory {
    FAST_TYPING("fast_typing", "Rychlé psaní"),
    SLOW_TYPING("slow_typing", "Pomalé psaní"),
    SPACE("space", "Mezerník"),
    ESC("esc", "Klávesa ESC"),
    MOUSE_CLICK("mouse_click", "Kliknutí myši"),
    SILENCE("silence", "Ticho"),
    CABLE_PLUG("cable_plug", "Zapojení kabelu"),
    LAPTOP_CLOSE("laptop_close", "Zaklapnutí notebooku");

    private final String folderName;
    private final String displayName;

    SoundCategory(String folderName, String displayName) {
        this.folderName = folderName;
        this.displayName = displayName;
    }

    public String getFolderName() {
        return folderName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static SoundCategory fromFolderName(String folderName) {
        for (SoundCategory category : values()) {
            if (category.folderName.equalsIgnoreCase(folderName)) {
                return category;
            }
        }
        throw new IllegalArgumentException("Neznámá kategorie: " + folderName);
    }
}
