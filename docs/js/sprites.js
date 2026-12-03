// Olympus Trials: Java Odyssey — Exact Pixel-Art Sprite Generator (Offscreen Canvases)

window.OlympusSprites = (() => {
    const PALETTE = {
        K: "#14101B", W: "#F8F6F0", S: "#E6B896", s: "#B98462",
        G: "#F5C84B", g: "#B88322", B: "#D48844", b: "#8E5122",
        R: "#D93B3B", r: "#8A1E24", C: "#4FD4E8", c: "#237FA3",
        M: "#B6C2D2", m: "#667387", P: "#B972FA", p: "#5E2D8C",
        E: "#3CE09B", e: "#1A7A58", O: "#7B4B2A", o: "#4D2D18",
        T: "#2E384D", t: "#1C2230", Y: "#FFF27A"
    };

    function renderMatrix(rows, flash = false) {
        const h = rows.length;
        const w = Math.max(...rows.map(r => r.length));
        const canvas = document.createElement("canvas");
        canvas.width = w;
        canvas.height = h;
        const ctx = canvas.getContext("2d");
        for (let y = 0; y < h; y++) {
            const row = rows[y];
            for (let x = 0; x < row.length; x++) {
                const ch = row[x];
                if (ch === "." || ch === " ") continue;
                const col = PALETTE[ch];
                if (!col) continue;
                ctx.fillStyle = flash ? "#FFF8E7" : col;
                ctx.fillRect(x, y, 1, 1);
            }
        }
        return canvas;
    }

    function makeBobFrames(base) {
        const bobbed = base.slice(1).concat([".".repeat(base[0].length)]);
        return {
            idleA: renderMatrix(base, false),
            idleB: renderMatrix(bobbed, false),
            flash: renderMatrix(base, true)
        };
    }

    const HERO_A = [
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
    ];

    const HERO_B = [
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
    ];

    const ENEMY_GRIDS = {
        TROJAN_WARRIOR: [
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
        ],
        AGAMEMNON: [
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
        ],
        ODYSSEUS: [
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
        ],
        HERACLES: [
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
        ],
        ACHILLES: [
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
        ],
        PERSEUS: [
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
        ],
        NEMESIS: [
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
        ],
        ATHENA: [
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
        ],
        ZEUS: [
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
        ]
    };

    const HEART_GRID = [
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
    ];

    function buildHeart(kind) {
        const h = HEART_GRID.length;
        const w = HEART_GRID[0].length;
        const mid = Math.floor(w / 2);
        const canvas = document.createElement("canvas");
        canvas.width = w;
        canvas.height = h;
        const ctx = canvas.getContext("2d");
        for (let y = 0; y < h; y++) {
            for (let x = 0; x < w; x++) {
                const c = HEART_GRID[y][x];
                if (c === ".") continue;
                if (c === "K") {
                    ctx.fillStyle = "#1A0F1A";
                } else {
                    const filled = kind === "FULL" || (kind === "HALF" && x <= mid);
                    if (!filled) ctx.fillStyle = "#332838";
                    else if (c === "W") ctx.fillStyle = "#FFB3C1";
                    else ctx.fillStyle = "#E63950";
                }
                ctx.fillRect(x, y, 1, 1);
            }
        }
        return canvas;
    }

    const hero = {
        idleA: renderMatrix(HERO_A, false),
        idleB: renderMatrix(HERO_B, false),
        flash: renderMatrix(HERO_A, true)
    };

    const enemies = {};
    for (const [id, grid] of Object.entries(ENEMY_GRIDS)) {
        enemies[id] = makeBobFrames(grid);
    }

    const hearts = {
        FULL: buildHeart("FULL"),
        HALF: buildHeart("HALF"),
        EMPTY: buildHeart("EMPTY")
    };

    return {
        getHero: () => hero,
        getEnemy: (id) => enemies[id],
        hearts
    };
})();
