package com.olympus.quiz.graphics;

import com.olympus.quiz.model.EnemyDefinition;
import javafx.scene.image.PixelReader;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

/**
 * Handcrafted indie 2D pixel-art sprite generator for the Player Hero,
 * all 9 Greek mythology enemies (2 idle animation frames + hit-flash each),
 * and half-heart precision health icons.
 */
public final class PixelSpriteFactory {

    public record SpriteFrames(WritableImage idleA, WritableImage idleB, WritableImage flash) {}

    private static final SpriteFrames HERO_SPRITE = buildHeroSprite();
    private static final Map<EnemyDefinition, SpriteFrames> ENEMY_SPRITES = new EnumMap<>(EnemyDefinition.class);
    private static final WritableImage FULL_HEART;
    private static final WritableImage HALF_HEART;
    private static final WritableImage EMPTY_HEART;

    static {
        for (EnemyDefinition def : EnemyDefinition.values()) {
            ENEMY_SPRITES.put(def, buildEnemySprite(def));
        }
        FULL_HEART = buildHeartSprite(HeartKind.FULL);
        HALF_HEART = buildHeartSprite(HeartKind.HALF);
        EMPTY_HEART = buildHeartSprite(HeartKind.EMPTY);
    }

    private enum HeartKind { FULL, HALF, EMPTY }

    private PixelSpriteFactory() {}

    public static SpriteFrames getHero() {
        return HERO_SPRITE;
    }

    public static SpriteFrames getEnemy(EnemyDefinition def) {
        return ENEMY_SPRITES.get(def);
    }

    public static WritableImage getFullHeart() { return FULL_HEART; }
    public static WritableImage getHalfHeart() { return HALF_HEART; }
    public static WritableImage getEmptyHeart() { return EMPTY_HEART; }

    private static Map<Character, Color> basePalette() {
        Map<Character, Color> p = new HashMap<>();
        p.put('K', Color.web("#14101B")); // Ink outline
        p.put('W', Color.web("#F8F6F0")); // Crisp highlight / white
        p.put('S', Color.web("#E6B896")); // Warm skin
        p.put('s', Color.web("#B98462")); // Shaded skin
        p.put('G', Color.web("#F5C84B")); // Bright gold
        p.put('g', Color.web("#B88322")); // Shaded gold
        p.put('B', Color.web("#D48844")); // Bronze bright
        p.put('b', Color.web("#8E5122")); // Bronze dark
        p.put('R', Color.web("#D93B3B")); // Crimson
        p.put('r', Color.web("#8A1E24")); // Dark crimson
        p.put('C', Color.web("#4FD4E8")); // Cyan arcane / sky
        p.put('c', Color.web("#237FA3")); // Deep azure
        p.put('M', Color.web("#B6C2D2")); // Steel / silver
        p.put('m', Color.web("#667387")); // Dark steel
        p.put('P', Color.web("#B972FA")); // Amethyst / divine purple
        p.put('p', Color.web("#5E2D8C")); // Deep purple
        p.put('E', Color.web("#3CE09B")); // Gorgon emerald
        p.put('e', Color.web("#1A7A58")); // Deep emerald
        p.put('O', Color.web("#7B4B2A")); // Wood / leather
        p.put('o', Color.web("#4D2D18")); // Dark wood
        p.put('T', Color.web("#2E384D")); // Tunic slate
        p.put('t', Color.web("#1C2230")); // Deep cloth
        p.put('Y', Color.web("#FFF27A")); // Lightning yellow
        return p;
    }

    private static SpriteFrames buildHeroSprite() {
        // Player Hero (Java Hoplite) facing RIGHT: Azure plume, bronze cuirass, glowing cyan sword & shield
        String[] frameA = {
                "......KKKK..........",
                ".....KCCCCK.........",
                "....KCCcCCCK........",
                ".....KKGBGKK........",
                ".....KGBBGBK.....K..",
                ".....KGKKBGK....KWK.",
                ".....KBGGBGK...KCCK.",
                "....KKBBBBKK..KCCK..",
                "...KccKBBKccKKCCK...",
                "..KcccKBGKccKCK.....",
                "..KccKGBBGKGGK......",
                "..KcKKBBBBKKK.......",
                "..KcKGTBGTKK........",
                "...KKGTTTTGK........",
                "....KGBBBBGK........",
                "....KTTKKTTK........",
                "....KTTKKTTK........",
                "....KBBKKBBK........",
                "....KbbKKbbK........",
                "...KKbbKKbbKK.......",
                "...KKKK..KKKK......."
        };
        String[] frameB = {
                "....................",
                "......KKKK..........",
                ".....KCCCCK.........",
                "....KCCcCCCK.....K..",
                ".....KKGBGKK....KWK.",
                ".....KGBBGBK...KCCK.",
                ".....KGKKBGK..KCCK..",
                ".....KBGGBGK.KCCK...",
                "....KKBBBBKKKCK.....",
                "...KccKBBKccGGK.....",
                "..KcccKBGKccKK......",
                "..KccKGBBGKK........",
                "..KcKKBBBBKK........",
                "...KKGTBGTK.........",
                "....KGTTTTGK........",
                "....KGBBBBGK........",
                "....KTTKKTTK........",
                "....KBBKKBBK........",
                "....KbbKKbbK........",
                "...KKbbKKbbKK.......",
                "...KKKK..KKKK......."
        };
        Map<Character, Color> pal = basePalette();
        WritableImage imgA = renderMatrix(frameA, pal, false);
        WritableImage imgB = renderMatrix(frameB, pal, false);
        return new SpriteFrames(imgA, imgB, toWhiteFlash(imgA));
    }

    private static SpriteFrames buildEnemySprite(EnemyDefinition def) {
        Map<Character, Color> pal = basePalette();
        return switch (def) {
            case TROJAN_WARRIOR -> makeFrames(new String[]{
                    ".........KKKK.......",
                    "........KRRRRK......",
                    ".......KRRrRRRK.....",
                    "..K.....KKBBKK......",
                    ".KWK....KBBBBK......",
                    "..KMKK..KBKKBK......",
                    "...KOOOKKBBBBK......",
                    "....KOOOKBBBBKK.....",
                    ".....KKOOBGGBKrrK...",
                    "......KBBBBBBKrrrK..",
                    ".....KGBBGBBBKrrrK..",
                    "....KGBBGGGBBKrrK...",
                    "....KGBBGBBBBKrrK...",
                    ".....KBBBBBBKKrK....",
                    "......KRRRRRK.......",
                    "......KrrKrrK.......",
                    "......KBBKBBK.......",
                    "......KbbKbbK.......",
                    ".....KKbbKbbKK......",
                    ".....KKKK.KKKK......"
            }, pal, false);

            case AGAMEMNON -> makeFrames(new String[]{
                    ".......KKGKK........",
                    "......KGKGGGK.......",
                    "......KGGGGGKK......",
                    "......KGKGKGK.......",
                    "......KGGKGGK.......",
                    "......KgggggK.......",
                    ".KK...KKGGGKK.......",
                    "KMMK.KrrKBGKrrK.....",
                    ".KMMKKrrGBGKrRRK....",
                    "..KMMKKGBBBGKRRRKK..",
                    "...KGGKGBGBGKRRRRK..",
                    "....KKKGBBBGKRRRRK..",
                    "......KGGBGGKrrrRK..",
                    "......KRRRRRKrrrrK..",
                    ".....KrrRRRrrKrrK...",
                    ".....KrrKKKrrKKK....",
                    "......KGGKGGK.......",
                    "......KggKggK.......",
                    ".....KKggKggKK......",
                    ".....KKKK.KKKK......"
            }, pal, false);

            case ODYSSEUS -> makeFrames(new String[]{
                    ".........KKKK.......",
                    "........KccccK......",
                    "....KK..KcSScK......",
                    "...KOGK.KcKKcK......",
                    "..KOGK..KSSSSK......",
                    ".KOGWK..KccccKK.....",
                    ".KOYWWKKccBBccKK....",
                    ".KOGWK.KccBBcccKK...",
                    "..KOGK..KBBBBcccK...",
                    "...KOGK.KBGGBcccK...",
                    "....KK..KBBBBcccK...",
                    "........KcccccccK...",
                    "........KccTTccK....",
                    "........KTTKTTK.....",
                    "........KBBKBBK.....",
                    "........KbbKbbK.....",
                    ".......KKbbKbbKK....",
                    ".......KKKK.KKKK...."
            }, pal, false);

            case HERACLES -> makeFrames(new String[]{
                    ".......KKKKKK.......",
                    "......KGGGGGGK......",
                    ".....KGgGGGGgGK.....",
                    ".....KGGSSSSGGK.....",
                    ".KKK.KGKSKKSKGK.....",
                    "KOOOKKGSSSSSSGK.....",
                    "KOoOKKggSSSSggKK....",
                    "KOOOK.KSSsSSsSgGK...",
                    ".KOOOKKSSSSSSKGGK...",
                    "..KOOOKsSSSSsKGgK...",
                    "...KKOKKOOOOOKgK....",
                    "......KOGGGOGK......",
                    "......KOoOOoOK......",
                    "......KSSKKSSK......",
                    "......KssKKssK......",
                    "......KOOKKOOK......",
                    ".....KKooKKooKK.....",
                    ".....KKKK..KKKK....."
            }, pal, false);

            case ACHILLES -> makeFrames(new String[]{
                    "........KKKKK.......",
                    ".......KRRRRRK......",
                    "......KRGGGRRRK.....",
                    ".K.....KKGGGKK......",
                    "KYK....KGGGGGK......",
                    ".KGGKK.KGKKKGK......",
                    "..KGGGKKGGGGGKK.....",
                    "...KGGGKGGWGGKGGK...",
                    "....KKGGGGGGGKGGWK..",
                    ".....KGGWGGWGGKGGK..",
                    "....KGWWGGGGGGKGGK..",
                    "....KGGGGWGGGGKggK..",
                    ".....KGGGGGGGKKggK..",
                    "......KRRRRRRK......",
                    "......KGGKKGGK......",
                    "......KGGKKGGK......",
                    "......KggKKggK......",
                    ".....KKggKKggKK.....",
                    ".....KKKK..KKKK....."
            }, pal, false);

            case PERSEUS -> makeFrames(new String[]{
                    ".......KWW.WWK......",
                    "........KMMMK.......",
                    ".......KMMSSMK......",
                    ".KK....KMKKSMK......",
                    "KMMK...KMMMMMK......",
                    "KMWK..KKTMMMTKK.....",
                    ".KMKKKEEKMMMKccK....",
                    "..KGGKEEKGBGKcccK...",
                    "...KKKEWEKBBKcccK...",
                    ".....KEEEKBBKccK....",
                    "......KKKTTTTccK....",
                    "........KTTTTKK.....",
                    "........KTTKTTK.....",
                    ".......KMMKKMMK.....",
                    "......KWmMKKMmWK....",
                    ".....KKWWKKKKWWKK...",
                    ".....KKKK....KKKK..."
            }, pal, false);

            case NEMESIS -> makeFrames(new String[]{
                    "........KKKK........",
                    ".......KPPPPK.......",
                    "....KK.KPSSPK.KK....",
                    "...KppKKPKKPKKppK...",
                    "..KpppKKPSSPKKpppK..",
                    ".KppPPKPPPPPPKPPppK.",
                    "KppPPKKppGGppKKPPppK",
                    "KppPKGGKppppKGGKppPK",
                    ".KKKGYGKppppKGYGKKK.",
                    "....KKK.KppK.KKK....",
                    ".......KppppK.......",
                    "......KppPPppK......",
                    "......KppPPppK......",
                    ".....KppPPPPppK.....",
                    ".....KppppppppK.....",
                    "......KKppppKK......",
                    ".......KPPPK........",
                    "........KKK........."
            }, pal, false);

            case ATHENA -> makeFrames(new String[]{
                    "........KKKK........",
                    ".......KGGGGK.......",
                    "......KGCWWCGK......",
                    ".......KGGGGK.......",
                    ".K.....KGSSGK.......",
                    "KCK....KGKKGK.......",
                    "KCK...KKGGGGKK......",
                    ".KCK.KCCKWWKGGK.....",
                    "..KCKKCCKWGKGGWK....",
                    "...KKCCKGGGGKGGK....",
                    "....KCCKWWWWKGGK....",
                    ".....KKKWWGWKggK....",
                    ".......KWWWWKKK.....",
                    "......KWWCCWWK......",
                    "......KWWCCWWK......",
                    "......KWWWWWWK......",
                    "......KGGKKGGK......",
                    ".....KKggKKggKK.....",
                    ".....KKKK..KKKK....."
            }, pal, false);

            case ZEUS -> makeFrames(new String[]{
                    ".......KKGGKK.......",
                    "......KWWGGWWK......",
                    "..KYK.KWWWWWWK......",
                    ".KYYK.KWKSSKWK......",
                    "KYYK..KWWSSWWK......",
                    ".KYYK.KWWWWWWK......",
                    "..KYYKKWWGGWWKK.....",
                    "...KYYKWWWWWWKPPK...",
                    "....KKKWWGGWWKPPPK..",
                    ".....KWWWWWWWKPPPK..",
                    "......KWWGGWWKppK...",
                    "......KWWWWWWKppK...",
                    ".....KWWPPPPWWKK....",
                    ".....KWWPPPPWWK.....",
                    "......KWWWWWWK......",
                    ".......KKYYKK.......",
                    "........KYYK........",
                    ".........KK........."
            }, pal, false);
        };
    }

    private static SpriteFrames makeFrames(String[] base, Map<Character, Color> pal, boolean flip) {
        // Generate subtle idle-bob second frame by shifting body up 1 pixel
        String[] bobbed = new String[base.length];
        String emptyRow = ".".repeat(base[0].length());
        System.arraycopy(base, 1, bobbed, 0, base.length - 1);
        bobbed[base.length - 1] = emptyRow;

        WritableImage imgA = renderMatrix(base, pal, flip);
        WritableImage imgB = renderMatrix(bobbed, pal, flip);
        return new SpriteFrames(imgA, imgB, toWhiteFlash(imgA));
    }

    private static WritableImage buildHeartSprite(HeartKind kind) {
        String[] grid = {
                "..KKK...KKK..",
                ".KRRRK.KRRRK.",
                "KRWWWRKRRRRRK",
                "KRWWRRRRRRRRK",
                "KRRRRRRRRRRRK",
                "KRRRRRRRRRRRK",
                ".KRRRRRRRRRK.",
                "..KRRRRRRRK..",
                "...KRRRRRK...",
                "....KRRRK....",
                ".....KRK.....",
                "......K......"
        };
        int h = grid.length;
        int w = grid[0].length();
        WritableImage img = new WritableImage(w, h);
        PixelWriter pw = img.getPixelWriter();

        Color outline = Color.web("#1A0F1A");
        Color fillFull = Color.web("#E63950");
        Color shine = Color.web("#FFB3C1");
        Color fillEmpty = Color.web("#332838");

        int mid = w / 2;
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                char c = grid[y].charAt(x);
                if (c == '.') continue;
                if (c == 'K') {
                    pw.setColor(x, y, outline);
                } else {
                    boolean filled = switch (kind) {
                        case FULL -> true;
                        case HALF -> x <= mid;
                        case EMPTY -> false;
                    };
                    if (!filled) {
                        pw.setColor(x, y, fillEmpty);
                    } else if (c == 'W') {
                        pw.setColor(x, y, shine);
                    } else {
                        pw.setColor(x, y, fillFull);
                    }
                }
            }
        }
        return img;
    }

    private static WritableImage renderMatrix(String[] rows, Map<Character, Color> palette, boolean flipX) {
        int h = rows.length;
        int w = 0;
        for (String r : rows) w = Math.max(w, r.length());

        WritableImage img = new WritableImage(w, h);
        PixelWriter pw = img.getPixelWriter();
        for (int y = 0; y < h; y++) {
            String row = rows[y];
            for (int x = 0; x < row.length(); x++) {
                char ch = row.charAt(x);
                if (ch == '.' || ch == ' ') continue;
                Color color = palette.get(ch);
                if (color != null) {
                    int px = flipX ? (w - 1 - x) : x;
                    pw.setColor(px, y, color);
                }
            }
        }
        return img;
    }

    private static WritableImage toWhiteFlash(WritableImage src) {
        int w = (int) src.getWidth();
        int h = (int) src.getHeight();
        WritableImage out = new WritableImage(w, h);
        PixelReader pr = src.getPixelReader();
        PixelWriter pw = out.getPixelWriter();
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                Color c = pr.getColor(x, y);
                if (c.getOpacity() > 0.1) {
                    pw.setColor(x, y, Color.web("#FFF8E7"));
                }
            }
        }
        return out;
    }
}
