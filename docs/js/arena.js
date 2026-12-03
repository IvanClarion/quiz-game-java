// Olympus Trials: Java Odyssey — 9 Greek Arenas, Particle System, Attack VFX & 60 FPS Canvas

window.OlympusArena = (() => {
    const { LEVELS, getMaxPhaseHp, getRemainingPhaseHp, isBoss } = window.OlympusData;
    const Sprites = window.OlympusSprites;

    function hexToRgba(hex, alpha) {
        const clean = hex.replace("#", "");
        const n = parseInt(clean, 16);
        const r = (n >> 16) & 255;
        const g = (n >> 8) & 255;
        const b = n & 255;
        return `rgba(${r},${g},${b},${Math.max(0, Math.min(1, alpha))})`;
    }

    function roundRectPath(ctx, x, y, w, h, r) {
        ctx.beginPath();
        ctx.roundRect(x, y, w, h, r);
    }

    // ---------- 9 Greek Mythology Parallax Backdrops ----------
    const Backdrop = {
        render(ctx, theme, w, h, timeSec) {
            const groundY = h * 0.77;
            switch (theme) {
                case "GATES_OF_TROY":
                    this.drawSky(ctx, w, groundY, "#1D2B4C", "#6A4B5C", "#E08E5A");
                    this.drawCelestial(ctx, w * 0.78, h * 0.24, 34, hexToRgba("#FFE49E", 0.9), hexToRgba("#FF9F5A", 0.25));
                    this.drawMountains(ctx, w, groundY, "#2B2335", 0.55);
                    this.drawTroyWalls(ctx, w, groundY, false);
                    this.drawDoricColumns(ctx, w, groundY, "#3D3140", "#5B4A58");
                    this.drawMarbleFloor(ctx, w, h, groundY, "#4A3A3A", "#2C2229", "#C99A5B");
                    break;
                case "MYCENAEAN_CAMP":
                    this.drawSky(ctx, w, groundY, "#191229", "#5C2235", "#D95D39");
                    this.drawCelestial(ctx, w * 0.25, h * 0.22, 28, hexToRgba("#FF9B71", 0.85), hexToRgba("#E03E36", 0.28));
                    this.drawMountains(ctx, w, groundY, "#241522", 0.60);
                    this.drawCampTents(ctx, w, groundY);
                    this.drawDoricColumns(ctx, w, groundY, "#331D27", "#57313C");
                    this.drawMarbleFloor(ctx, w, h, groundY, "#3F262A", "#231419", "#D8824B");
                    break;
                case "WOODEN_HORSE":
                    this.drawSky(ctx, w, groundY, "#140E1C", "#4E1B24", "#C84B24");
                    this.drawMountains(ctx, w, groundY, "#1D111A", 0.50);
                    this.drawTroyWalls(ctx, w, groundY, true);
                    this.drawWoodenHorse(ctx, w * 0.50, groundY);
                    this.drawDoricColumns(ctx, w, groundY, "#2E1A1E", "#543235");
                    this.drawMarbleFloor(ctx, w, h, groundY, "#382321", "#1F1314", "#E68A3E");
                    break;
                case "NEMEAN_RUINS":
                    this.drawSky(ctx, w, groundY, "#102833", "#275359", "#C29B59");
                    this.drawCelestial(ctx, w * 0.52, h * 0.22, 30, hexToRgba("#FFF0B8", 0.85), hexToRgba("#E0B96B", 0.24));
                    this.drawMountains(ctx, w, groundY, "#1C3236", 0.52);
                    this.drawRuinedTemple(ctx, w * 0.50, groundY, "#2A4143");
                    this.drawDoricColumns(ctx, w, groundY, "#2D3F3D", "#4D665E");
                    this.drawMarbleFloor(ctx, w, h, groundY, "#3C463B", "#212A24", "#C6A85B");
                    break;
                case "SCAMANDER_PLAINS":
                    this.drawSky(ctx, w, groundY, "#211229", "#782936", "#E8A24A");
                    this.drawCelestial(ctx, w * 0.72, h * 0.25, 36, hexToRgba("#FFD57A", 0.9), hexToRgba("#E66C37", 0.26));
                    this.drawMountains(ctx, w, groundY, "#331926", 0.58);
                    this.drawDoricColumns(ctx, w, groundY, "#42222B", "#6D3D41");
                    this.drawMarbleFloor(ctx, w, h, groundY, "#4A2E2B", "#2B181A", "#E6B954");
                    break;
                case "GORGON_CAVERN":
                    this.drawSky(ctx, w, groundY, "#0A1419", "#133133", "#245C53");
                    this.drawStalactites(ctx, w);
                    this.drawCelestial(ctx, w * 0.50, h * 0.34, 42, hexToRgba("#4AE6B0", 0.20), hexToRgba("#26A67D", 0.12));
                    this.drawDoricColumns(ctx, w, groundY, "#152B2B", "#29524D");
                    this.drawMarbleFloor(ctx, w, h, groundY, "#213838", "#101E20", "#42C79A");
                    break;
                case "BRIDGE_OF_FATE":
                    this.drawSky(ctx, w, groundY, "#090817", "#231542", "#5A2E7A");
                    this.drawStars(ctx, w, groundY, timeSec);
                    this.drawCelestial(ctx, w * 0.50, h * 0.24, 34, hexToRgba("#E8D6FF", 0.85), hexToRgba("#A864F5", 0.24));
                    this.drawDoricColumns(ctx, w, groundY, "#211838", "#44306B");
                    this.drawMarbleFloor(ctx, w, h, groundY, "#2D2147", "#161026", "#B978F5");
                    break;
                case "CLOUD_PARTHENON":
                    this.drawSky(ctx, w, groundY, "#12244A", "#2C5891", "#9EC8E8");
                    this.drawStars(ctx, w, groundY * 0.55, timeSec);
                    this.drawClouds(ctx, w, groundY, timeSec, hexToRgba("#EAF3FF", 0.28));
                    this.drawParthenon(ctx, w * 0.50, groundY, hexToRgba("#D4DCE8", 0.35));
                    this.drawDoricColumns(ctx, w, groundY, "#546B8A", "#8CA3BF");
                    this.drawMarbleFloor(ctx, w, h, groundY, "#4E5C73", "#2A3447", "#F2CE6B");
                    break;
                case "MOUNT_OLYMPUS":
                default:
                    this.drawSky(ctx, w, groundY, "#0A0C20", "#292252", "#6B4F8A");
                    this.drawStars(ctx, w, groundY * 0.65, timeSec);
                    this.drawClouds(ctx, w, groundY, timeSec * 1.4, hexToRgba("#B39CE8", 0.24));
                    this.drawParthenon(ctx, w * 0.50, groundY, hexToRgba("#FFE596", 0.30));
                    this.drawDoricColumns(ctx, w, groundY, "#332D52", "#665B96");
                    if ((timeSec % 4.7) < 0.14) {
                        ctx.fillStyle = hexToRgba("#FFF8C4", 0.16);
                        ctx.fillRect(0, 0, w, groundY);
                        this.drawBackgroundBolt(ctx, w * 0.64, 0, groundY * 0.72);
                    }
                    this.drawMarbleFloor(ctx, w, h, groundY, "#3A3352", "#1C182E", "#FFE066");
                    break;
            }
        },

        emberColor(theme) {
            if (["GATES_OF_TROY", "MYCENAEAN_CAMP", "WOODEN_HORSE"].includes(theme)) return "#FF9B42";
            if (["NEMEAN_RUINS", "SCAMANDER_PLAINS"].includes(theme)) return "#F5CF6B";
            if (theme === "GORGON_CAVERN") return "#42E3A9";
            if (theme === "BRIDGE_OF_FATE") return "#C78CFF";
            if (theme === "CLOUD_PARTHENON") return "#A8E1FF";
            return "#FFF07C";
        },

        drawSky(ctx, w, h, top, mid, bot) {
            const g = ctx.createLinearGradient(0, 0, 0, h);
            g.addColorStop(0, top);
            g.addColorStop(0.55, mid);
            g.addColorStop(1, bot);
            ctx.fillStyle = g;
            ctx.fillRect(0, 0, w, h);
        },

        drawCelestial(ctx, cx, cy, r, core, halo) {
            ctx.fillStyle = halo;
            ctx.beginPath();
            ctx.arc(cx, cy, r * 1.9, 0, Math.PI * 2);
            ctx.fill();
            ctx.fillStyle = core;
            ctx.beginPath();
            ctx.arc(cx, cy, r, 0, Math.PI * 2);
            ctx.fill();
        },

        drawStars(ctx, w, maxH, timeSec) {
            for (let i = 0; i < 42; i++) {
                const sx = ((i * 197.3) % 1.0) * w;
                const sy = ((i * 83.7) % 1.0) * maxH * 0.85;
                const twinkle = Math.max(0.15, Math.min(1.0, 0.55 + 0.45 * Math.sin(timeSec * 2.4 + i)));
                ctx.fillStyle = `rgba(255,250,230,${twinkle * 0.85})`;
                const sz = i % 4 === 0 ? 3 : 2;
                ctx.fillRect(sx, sy, sz, sz);
            }
        },

        drawClouds(ctx, w, groundY, timeSec, color) {
            ctx.fillStyle = color;
            for (let i = 0; i < 5; i++) {
                const cx = ((i * 290 + timeSec * (12 + i * 3)) % (w + 260)) - 130;
                const cy = groundY - 40 - (i % 3) * 32;
                roundRectPath(ctx, cx, cy, 170 + (i % 2) * 50, 26, 13);
                ctx.fill();
                roundRectPath(ctx, cx + 30, cy - 12, 110, 22, 11);
                ctx.fill();
            }
        },

        drawMountains(ctx, w, groundY, color, factor) {
            ctx.fillStyle = color;
            const pts = [
                [0, groundY - 40],
                [w * 0.14, groundY - groundY * 0.32 * factor],
                [w * 0.30, groundY - groundY * 0.18 * factor],
                [w * 0.48, groundY - groundY * 0.40 * factor],
                [w * 0.66, groundY - groundY * 0.22 * factor],
                [w * 0.84, groundY - groundY * 0.35 * factor],
                [w, groundY - 45],
                [w, groundY],
                [0, groundY]
            ];
            ctx.beginPath();
            ctx.moveTo(pts[0][0], pts[0][1]);
            for (let i = 1; i < pts.length; i++) ctx.lineTo(pts[i][0], pts[i][1]);
            ctx.closePath();
            ctx.fill();
        },

        drawTroyWalls(ctx, w, groundY, burning) {
            ctx.fillStyle = burning ? "#251418" : "#3A2C34";
            const wallY = groundY - 58;
            ctx.fillRect(w * 0.15, wallY, w * 0.70, 58);
            for (let x = w * 0.15; x < w * 0.85; x += 28) {
                ctx.fillRect(x, wallY - 12, 16, 12);
            }
            ctx.fillStyle = "#140D14";
            roundRectPath(ctx, w * 0.46, groundY - 44, w * 0.08, 48, 12);
            ctx.fill();
        },

        drawCampTents(ctx, w, groundY) {
            ctx.fillStyle = "#331820";
            for (const cx of [w * 0.22, w * 0.36, w * 0.65, w * 0.80]) {
                ctx.beginPath();
                ctx.moveTo(cx - 34, groundY);
                ctx.lineTo(cx, groundY - 48);
                ctx.lineTo(cx + 34, groundY);
                ctx.closePath();
                ctx.fill();
            }
        },

        drawWoodenHorse(ctx, cx, groundY) {
            ctx.fillStyle = "#1C0E10";
            ctx.fillRect(cx - 42, groundY - 76, 82, 34);
            ctx.fillRect(cx - 36, groundY - 42, 12, 42);
            ctx.fillRect(cx + 22, groundY - 42, 12, 42);
            ctx.beginPath();
            ctx.moveTo(cx + 20, groundY - 74);
            ctx.lineTo(cx + 46, groundY - 118);
            ctx.lineTo(cx + 62, groundY - 106);
            ctx.lineTo(cx + 48, groundY - 94);
            ctx.lineTo(cx + 30, groundY - 62);
            ctx.closePath();
            ctx.fill();
        },

        drawRuinedTemple(ctx, cx, groundY, color) {
            ctx.fillStyle = color;
            ctx.fillRect(cx - 110, groundY - 12, 220, 12);
            for (let i = -2; i <= 2; i++) {
                const colH = i === 0 ? 55 : (i === 1 ? 82 : 95);
                ctx.fillRect(cx + i * 42 - 8, groundY - 12 - colH, 16, colH);
            }
        },

        drawParthenon(ctx, cx, groundY, color) {
            ctx.fillStyle = color;
            ctx.beginPath();
            ctx.moveTo(cx - 150, groundY - 108);
            ctx.lineTo(cx, groundY - 152);
            ctx.lineTo(cx + 150, groundY - 108);
            ctx.closePath();
            ctx.fill();
            ctx.fillRect(cx - 144, groundY - 108, 288, 12);
            for (let i = -3; i <= 3; i++) {
                ctx.fillRect(cx + i * 42 - 7, groundY - 96, 14, 96);
            }
        },

        drawStalactites(ctx, w) {
            ctx.fillStyle = "#0A1A1D";
            for (let i = 0; i < 16; i++) {
                const sx = i * (w / 15);
                const len = 30 + ((i * 37) % 58);
                ctx.beginPath();
                ctx.moveTo(sx - 18, 0);
                ctx.lineTo(sx, len);
                ctx.lineTo(sx + 18, 0);
                ctx.closePath();
                ctx.fill();
            }
        },

        drawDoricColumns(ctx, w, groundY, shadow, highlight) {
            for (const x of [w * 0.04, w * 0.96 - 38]) {
                ctx.fillStyle = shadow;
                ctx.fillRect(x, 0, 38, groundY);
                ctx.fillStyle = highlight;
                ctx.fillRect(x + 6, 0, 6, groundY);
                ctx.fillRect(x + 18, 0, 5, groundY);
                ctx.fillRect(x - 6, groundY - 14, 50, 14);
            }
        },

        drawMarbleFloor(ctx, w, h, groundY, topHex, botHex, friezeHex) {
            const g = ctx.createLinearGradient(0, groundY, 0, h);
            g.addColorStop(0, topHex);
            g.addColorStop(1, botHex);
            ctx.fillStyle = g;
            ctx.fillRect(0, groundY, w, h - groundY);

            ctx.fillStyle = hexToRgba(friezeHex, 0.85);
            ctx.fillRect(0, groundY, w, 3);
            ctx.fillStyle = hexToRgba(friezeHex, 0.42);
            for (let x = 8; x < w; x += 28) {
                ctx.fillRect(x, groundY + 6, 16, 3);
                ctx.fillRect(x + 13, groundY + 6, 3, 9);
                ctx.fillRect(x + 6, groundY + 12, 10, 3);
            }
        },

        drawBackgroundBolt(ctx, x, yStart, yEnd) {
            ctx.strokeStyle = hexToRgba("#FFF8B8", 0.85);
            ctx.lineWidth = 3;
            let curX = x, curY = yStart;
            const step = (yEnd - yStart) / 6;
            ctx.beginPath();
            ctx.moveTo(curX, curY);
            for (let i = 0; i < 6; i++) {
                curX += i % 2 === 0 ? -18 : 22;
                curY += step;
                ctx.lineTo(curX, curY);
            }
            ctx.stroke();
        }
    };

    // ---------- Title Screen Animated Olympus Showcase ----------
    function createTitleShowcase(canvas) {
        let rafId = null;
        let lastTime = 0;
        let timeSec = 0;

        function render() {
            const w = canvas.width;
            const h = canvas.height;
            const ctx = canvas.getContext("2d");
            ctx.imageSmoothingEnabled = false;
            ctx.clearRect(0, 0, w, h);

            Backdrop.render(ctx, "MOUNT_OLYMPUS", w, h, timeSec);
            const tick = Math.floor(timeSec * 2.5) % 2 === 0;
            const groundY = h * 0.77;

            const heroImg = tick ? Sprites.getHero().idleA : Sprites.getHero().idleB;
            ctx.drawImage(heroImg, w * 0.16, groundY - 102, 92, 102);

            const bosses = [
                { id: "ODYSSEUS", aura: "#4A9AE8", x: w * 0.52, scale: 94, float: false },
                { id: "PERSEUS", aura: "#42C79A", x: w * 0.67, scale: 94, float: false },
                { id: "ZEUS", aura: "#FFE066", x: w * 0.81, scale: 110, float: true }
            ];
            for (const b of bosses) {
                const frames = Sprites.getEnemy(b.id);
                const img = tick ? frames.idleA : frames.idleB;
                const bob = b.float ? Math.sin(timeSec * 3.0) * 6 - 10 : 0;
                ctx.fillStyle = hexToRgba(b.aura, 0.22);
                ctx.beginPath();
                ctx.ellipse(b.x + b.scale * 0.46, groundY - b.scale * 0.45 + bob + 8, b.scale * 0.58, b.scale * 0.44, 0, 0, Math.PI * 2);
                ctx.fill();
                ctx.drawImage(img, b.x, groundY - b.scale + bob, b.scale * 0.92, b.scale);
            }
        }

        function loop(now) {
            if (!lastTime) lastTime = now;
            const dt = Math.min(0.05, (now - lastTime) / 1000);
            lastTime = now;
            timeSec += dt;
            render();
            rafId = requestAnimationFrame(loop);
        }

        return {
            start() {
                this.stop();
                lastTime = 0;
                render();
                rafId = requestAnimationFrame(loop);
            },
            stop() {
                if (rafId) {
                    cancelAnimationFrame(rafId);
                    rafId = null;
                }
            }
        };
    }

    // ---------- 60 FPS Battle Arena Canvas ----------
    function createBattleArena(canvas) {
        let rafId = null;
        let lastTime = 0;
        let timeSec = 0;
        let emberAccum = 0;

        let displayLevel = LEVELS[0];
        let displayEnemy = window.OlympusData.ENEMIES[0];
        let displayStage = 1;
        let displayHalfHearts = 10;
        let displayScore = 0;
        let displayStreak = 0;
        let displayEnemyHp = 3;
        let displayPlayerName = "JAVA HOPLITE";

        let shakeTimer = 0;
        let shakeMag = 0;
        let heroLunge = 0;
        let enemyLunge = 0;
        let heroFlash = 0;
        let enemyFlash = 0;
        let enemyAlpha = 1;
        let heroSlashActive = false;
        let heroSlashProg = 0;
        let activeEnemyVfx = null;
        let enemyVfxProg = 0;

        const particles = [];
        const floatingTexts = [];

        function burst(x, y, c1, c2, count, speed, gravity) {
            for (let i = 0; i < count; i++) {
                const a = Math.random() * Math.PI * 2;
                const mag = speed * (0.35 + Math.random() * 0.85);
                const maxLife = 0.38 + Math.random() * 0.45;
                particles.push({
                    x: x + (Math.random() - 0.5) * 18,
                    y: y + (Math.random() - 0.5) * 18,
                    vx: Math.cos(a) * mag,
                    vy: Math.sin(a) * mag - (gravity > 0 ? 45 : 0),
                    size: 3 + Math.floor(Math.random() * 5),
                    life: maxLife,
                    maxLife,
                    gravity,
                    color: Math.random() < 0.5 ? c1 : c2
                });
            }
        }

        function spawnEmber(w, h, color) {
            if (particles.length > 140) return;
            const maxLife = 1.6 + Math.random() * 1.6;
            particles.push({
                x: Math.random() * w,
                y: h * (0.65 + Math.random() * 0.35),
                vx: (Math.random() - 0.5) * 24,
                vy: -(18 + Math.random() * 34),
                size: 2 + Math.floor(Math.random() * 3),
                life: maxLife,
                maxLife,
                gravity: -4,
                color
            });
        }

        function addFloatingText(x, y, text, color, fontSize) {
            floatingTexts.push({ x, y, vy: -48, life: 1.35, maxLife: 1.35, text, color, fontSize });
        }

        function resizeCanvas() {
            const rect = canvas.getBoundingClientRect();
            const targetW = Math.max(640, Math.round(rect.width));
            const targetH = Math.max(220, Math.round(rect.height));
            if (canvas.width !== targetW || canvas.height !== targetH) {
                canvas.width = targetW;
                canvas.height = targetH;
            }
        }

        function update(dt) {
            timeSec += dt;
            emberAccum += dt;
            if (emberAccum >= 0.12 && canvas.width > 0) {
                emberAccum = 0;
                spawnEmber(canvas.width, canvas.height, Backdrop.emberColor(displayEnemy.backdropTheme));
            }
            if (shakeTimer > 0) shakeTimer = Math.max(0, shakeTimer - dt);
            if (heroLunge > 0) heroLunge = Math.max(0, heroLunge - dt * 3.2);
            if (enemyLunge > 0) enemyLunge = Math.max(0, enemyLunge - dt * 3.0);
            if (heroFlash > 0) heroFlash = Math.max(0, heroFlash - dt);
            if (enemyFlash > 0) enemyFlash = Math.max(0, enemyFlash - dt);
            if (heroSlashActive) {
                heroSlashProg += dt * 3.4;
                if (heroSlashProg >= 1) heroSlashActive = false;
            }
            if (activeEnemyVfx) {
                enemyVfxProg += dt * 2.6;
                if (enemyVfxProg >= 1) activeEnemyVfx = null;
            }
            for (let i = particles.length - 1; i >= 0; i--) {
                const p = particles[i];
                p.life -= dt;
                if (p.life <= 0) { particles.splice(i, 1); continue; }
                p.vy += p.gravity * dt;
                p.x += p.vx * dt;
                p.y += p.vy * dt;
            }
            for (let i = floatingTexts.length - 1; i >= 0; i--) {
                const f = floatingTexts[i];
                f.life -= dt;
                if (f.life <= 0) { floatingTexts.splice(i, 1); continue; }
                f.y += f.vy * dt;
                f.vy *= 0.96;
            }
        }

        function drawBoltSegment(ctx, x1, y1, x2, y2) {
            const segs = 7;
            ctx.beginPath();
            ctx.moveTo(x1, y1);
            for (let i = 1; i <= segs; i++) {
                const t = i / segs;
                const nx = x1 + (x2 - x1) * t + (i < segs ? (i % 2 === 0 ? 22 : -22) : 0);
                const ny = y1 + (y2 - y1) * t;
                ctx.lineTo(nx, ny);
            }
            ctx.stroke();
        }

        function drawEnemyVfx(ctx, vfx, sx, sy, tx, ty, p) {
            ctx.save();
            ctx.globalAlpha = Math.max(0, 1 - p * 0.85);
            const curX = sx + (tx - sx) * Math.min(1, p * 1.4);
            const curY = sy + (ty - sy) * Math.min(1, p * 1.4);

            if (vfx === "LIGHTNING_STRIKE") {
                if (p < 0.25) {
                    ctx.fillStyle = hexToRgba("#FFF9C4", 0.28 * (1 - p * 4));
                    ctx.fillRect(0, 0, canvas.width, canvas.height);
                }
                ctx.strokeStyle = "#FFE652";
                ctx.lineWidth = 7;
                drawBoltSegment(ctx, tx, 0, tx, ty + 32);
                ctx.strokeStyle = "#FFFFFF";
                ctx.lineWidth = 2.5;
                drawBoltSegment(ctx, tx, 0, tx, ty + 32);
            } else if (vfx === "ARROW_VOLLEY") {
                ctx.strokeStyle = "#FFD966";
                ctx.lineWidth = 4;
                for (let i = -1; i <= 1; i++) {
                    const ox = curX + i * 24, oy = curY + i * 16;
                    ctx.beginPath();
                    ctx.moveTo(ox + 34, oy - 6);
                    ctx.lineTo(ox - 16, oy + 4);
                    ctx.stroke();
                }
            } else if (vfx === "GORGON_BEAM" || vfx === "WISDOM_LANCE") {
                ctx.strokeStyle = vfx === "GORGON_BEAM" ? "#3CE09B" : "#66D9FF";
                ctx.lineWidth = 14 * (1 - p * 0.6);
                ctx.beginPath();
                ctx.moveTo(sx - 20, sy);
                ctx.lineTo(tx, ty);
                ctx.stroke();
                ctx.strokeStyle = "#FFFFFF";
                ctx.lineWidth = 4;
                ctx.beginPath();
                ctx.moveTo(sx - 20, sy);
                ctx.lineTo(tx, ty);
                ctx.stroke();
            } else if (vfx === "CLUB_SHOCKWAVE") {
                const rad = 24 + p * 95;
                ctx.strokeStyle = "#E3B464";
                ctx.lineWidth = 6 * (1 - p);
                ctx.beginPath();
                ctx.ellipse(tx, ty + 24, rad, rad * 0.28, 0, 0, Math.PI * 2);
                ctx.stroke();
            } else if (vfx === "RETRIBUTION_SLASH") {
                ctx.strokeStyle = "#C77DFF";
                ctx.lineWidth = 7;
                ctx.beginPath();
                ctx.moveTo(tx - 44, ty - 44); ctx.lineTo(tx + 44, ty + 44);
                ctx.moveTo(tx + 44, ty - 44); ctx.lineTo(tx - 44, ty + 44);
                ctx.stroke();
            } else {
                ctx.strokeStyle = vfx === "GOLDEN_THRUST" ? "#FFE066" : "#FF5E5E";
                ctx.lineWidth = 8 * (1 - p * 0.4);
                ctx.beginPath();
                ctx.moveTo(tx + 52, ty - 34); ctx.lineTo(tx - 42, ty + 34);
                ctx.stroke();
                ctx.strokeStyle = "#FFFFFF";
                ctx.lineWidth = 2.5;
                ctx.beginPath();
                ctx.moveTo(tx + 44, ty - 28); ctx.lineTo(tx - 36, ty + 28);
                ctx.stroke();
            }
            ctx.restore();
        }

        function renderHud(ctx, w) {
            const compact = w < 920;
            const pad = compact ? 10 : 16;
            const gapBetween = compact ? 8 : 14;
            const availW = w - pad * 2 - gapBetween * 2;
            const leftW = Math.min(264, Math.floor(availW * 0.31));
            const rightW = Math.min(285, Math.floor(availW * 0.33));
            const midW = Math.min(340, Math.max(170, availW - leftW - rightW));

            // Top-Left: Player 5-Heart Panel
            ctx.fillStyle = "rgba(14,12,22,0.82)";
            roundRectPath(ctx, pad, 12, leftW, 66, 10);
            ctx.fill();
            ctx.strokeStyle = hexToRgba("#C99A49", 0.72);
            ctx.lineWidth = 1.5;
            ctx.stroke();

            ctx.textAlign = "left";
            ctx.font = `bold ${compact ? 10 : 12}px Consolas, monospace`;
            ctx.fillStyle = "#F0D9A8";
            const maxChars = compact ? 9 : 14;
            const shortName = displayPlayerName.length > maxChars ? displayPlayerName.slice(0, maxChars) : displayPlayerName;
            ctx.fillText(`${shortName}  HP ${(displayHalfHearts / 2).toFixed(1)}/5.0`, pad + 10, 30);

            const heartStep = Math.min(32, Math.floor((leftW - 22) / 5));
            const heartW = Math.min(26, heartStep - 4);
            const heartH = Math.round(heartW * (12 / 13));
            for (let i = 0; i < 5; i++) {
                const rem = displayHalfHearts - i * 2;
                const hImg = rem >= 2 ? Sprites.hearts.FULL : (rem === 1 ? Sprites.hearts.HALF : Sprites.hearts.EMPTY);
                ctx.drawImage(hImg, pad + 10 + i * heartStep, 40, heartW, heartH);
            }

            // Top-Center: Level, Stage & Score Pill
            const midX = pad + leftW + gapBetween + Math.max(0, (availW - leftW - rightW - midW) / 2);
            const midCenterX = midX + midW / 2;
            ctx.fillStyle = "rgba(14,12,22,0.84)";
            roundRectPath(ctx, midX, 12, midW, 56, 10);
            ctx.fill();
            ctx.strokeStyle = hexToRgba(displayLevel.accentHex, 0.85);
            ctx.stroke();

            ctx.textAlign = "center";
            ctx.font = `bold ${compact ? 11 : 13}px Consolas, monospace`;
            ctx.fillStyle = displayLevel.accentHex;
            ctx.fillText(`LEVEL ${displayLevel.levelNumber} • ${displayLevel.tierTitle.toUpperCase()}`, midCenterX, 32);

            ctx.font = `bold ${compact ? 10 : 12}px Consolas, monospace`;
            ctx.fillStyle = "#EAE4D3";
            const streakPart = (!compact && displayStreak >= 2) ? ` • x${displayStreak}` : "";
            ctx.fillText(`STAGE ${displayStage}/10 • SCORE ${displayScore}${streakPart}`, midCenterX, 52);

            // Top-Right: Enemy Nameplate, Threat & Phase HP Pips
            const rightX = w - rightW - pad;
            ctx.fillStyle = "rgba(14,12,22,0.82)";
            roundRectPath(ctx, rightX, 12, rightW, 66, 10);
            ctx.fill();
            ctx.strokeStyle = hexToRgba(displayEnemy.auraHex, 0.82);
            ctx.stroke();

            ctx.textAlign = "right";
            ctx.font = `bold ${compact ? 12 : 14}px Consolas, monospace`;
            ctx.fillStyle = "#FFF2D6";
            ctx.fillText(displayEnemy.displayName.toUpperCase(), rightX + rightW - 12, 31);

            ctx.font = `bold ${compact ? 10 : 11}px Consolas, monospace`;
            ctx.fillStyle = "#FF7885";
            ctx.fillText(`${displayEnemy.rankBadge} • HIT ${displayLevel.damageFormatted} HP`, rightX + rightW - 12, 48);

            const maxPips = getMaxPhaseHp(displayEnemy);
            const pipGap = 5;
            const pipW = Math.min(36, Math.floor((rightW - 24 - (maxPips - 1) * pipGap) / maxPips));
            const totalPipW = maxPips * pipW + (maxPips - 1) * pipGap;
            const pipStartX = rightX + rightW - 12 - totalPipW;
            for (let i = 0; i < maxPips; i++) {
                ctx.fillStyle = i < displayEnemyHp ? displayEnemy.auraHex : "#2B2438";
                roundRectPath(ctx, pipStartX + i * (pipW + pipGap), 56, pipW, 12, 4);
                ctx.fill();
                ctx.strokeStyle = "#110D18";
                ctx.lineWidth = 1;
                ctx.stroke();
            }
        }

        function render() {
            resizeCanvas();
            const w = canvas.width;
            const h = canvas.height;
            const ctx = canvas.getContext("2d");
            ctx.imageSmoothingEnabled = false;
            ctx.clearRect(0, 0, w, h);

            ctx.save();
            if (shakeTimer > 0) {
                const dx = Math.sin(timeSec * 85) * shakeMag * (shakeTimer / 0.32);
                const dy = Math.cos(timeSec * 97) * shakeMag * 0.6 * (shakeTimer / 0.32);
                ctx.translate(dx, dy);
            }

            Backdrop.render(ctx, displayEnemy.backdropTheme, w, h, timeSec);

            const groundY = h * 0.77;
            const tick = Math.floor(timeSec * 2.4) % 2 === 0;

            // Hero
            const heroBaseX = w * 0.26;
            const heroX = heroBaseX + Math.sin(heroLunge * Math.PI) * (w * 0.20) - (heroFlash > 0 ? 12 : 0);
            const heroScale = Math.max(4.4, Math.min(6.2, h / 52));
            const heroFrames = Sprites.getHero();
            const heroImg = heroFlash > 0.10 ? heroFrames.flash : (tick ? heroFrames.idleA : heroFrames.idleB);
            const heroW = heroImg.width * heroScale;
            const heroH = heroImg.height * heroScale;
            const heroY = groundY - heroH + 6;

            ctx.fillStyle = "rgba(8,6,14,0.48)";
            ctx.beginPath();
            ctx.ellipse(heroX, groundY, heroW * 0.38, 8, 0, 0, Math.PI * 2);
            ctx.fill();
            ctx.drawImage(heroImg, Math.round(heroX - heroW / 2), Math.round(heroY), heroW, heroH);

            // Enemy
            const enemyBaseX = w * 0.73;
            const enemyX = enemyBaseX - Math.sin(enemyLunge * Math.PI) * (w * 0.18) + (enemyFlash > 0 ? 14 : 0);
            const bossBonus = isBoss(displayEnemy) ? 1.15 : 1.0;
            const enemyScale = Math.max(4.5, Math.min(6.4, h / 50)) * bossBonus;
            const enemyFrames = Sprites.getEnemy(displayEnemy.id);
            const enemyImg = enemyFlash > 0.10 ? enemyFrames.flash : (tick ? enemyFrames.idleA : enemyFrames.idleB);
            const enemyW = enemyImg.width * enemyScale;
            const enemyH = enemyImg.height * enemyScale;
            const floatOff = displayLevel.levelNumber === 3 ? Math.sin(timeSec * 3.2) * 7 - 8 : 0;
            const enemyY = groundY - enemyH + 6 + floatOff;

            ctx.fillStyle = hexToRgba(displayEnemy.auraHex, 0.16 + 0.06 * Math.sin(timeSec * 3.0));
            ctx.beginPath();
            ctx.ellipse(enemyX, enemyY + enemyH * 0.56, enemyW * 0.55, enemyH * 0.44, 0, 0, Math.PI * 2);
            ctx.fill();
            ctx.fillStyle = "rgba(8,6,14,0.50)";
            ctx.beginPath();
            ctx.ellipse(enemyX, groundY, enemyW * 0.40, 8, 0, 0, Math.PI * 2);
            ctx.fill();

            ctx.save();
            ctx.globalAlpha = enemyAlpha;
            ctx.drawImage(enemyImg, Math.round(enemyX - enemyW / 2), Math.round(enemyY), enemyW, enemyH);
            ctx.restore();

            // Active VFX
            if (heroSlashActive) {
                ctx.save();
                ctx.globalAlpha = 1 - heroSlashProg;
                ctx.strokeStyle = "#7CF5FF";
                ctx.lineWidth = 8 * (1 - heroSlashProg * 0.5);
                ctx.beginPath();
                ctx.arc(enemyX, enemyY + enemyH * 0.45, 56, -Math.PI * 0.45 + heroSlashProg * 0.4, Math.PI * 0.25 + heroSlashProg * 0.4);
                ctx.stroke();
                ctx.strokeStyle = "#FFF6B3";
                ctx.lineWidth = 3;
                ctx.beginPath();
                ctx.arc(enemyX, enemyY + enemyH * 0.45, 46, -Math.PI * 0.4 + heroSlashProg * 0.4, Math.PI * 0.2 + heroSlashProg * 0.4);
                ctx.stroke();
                ctx.restore();
            }
            if (activeEnemyVfx) {
                drawEnemyVfx(ctx, activeEnemyVfx, enemyX, enemyY + enemyH * 0.42, heroX, heroY + heroH * 0.45, enemyVfxProg);
            }

            // Particles
            for (const p of particles) {
                ctx.globalAlpha = Math.max(0, Math.min(1, p.life / p.maxLife));
                ctx.fillStyle = p.color;
                ctx.fillRect(Math.round(p.x), Math.round(p.y), p.size, p.size);
            }
            ctx.globalAlpha = 1;

            // Floating Combat Callouts
            ctx.textAlign = "center";
            for (const f of floatingTexts) {
                ctx.globalAlpha = Math.max(0, Math.min(1, f.life / (f.maxLife * 0.65)));
                ctx.font = `800 ${f.fontSize}px Consolas, monospace`;
                ctx.fillStyle = "rgba(12,10,18,0.92)";
                ctx.fillText(f.text, f.x + 2, f.y + 2);
                ctx.fillStyle = f.color;
                ctx.fillText(f.text, f.x, f.y);
            }
            ctx.globalAlpha = 1;
            ctx.restore();

            renderHud(ctx, w);
        }

        function loop(now) {
            if (!lastTime) lastTime = now;
            const dt = Math.min(0.05, (now - lastTime) / 1000);
            lastTime = now;
            update(dt);
            render();
            rafId = requestAnimationFrame(loop);
        }

        return {
            start() {
                this.stop();
                lastTime = 0;
                render();
                rafId = requestAnimationFrame(loop);
            },
            stop() {
                if (rafId) { cancelAnimationFrame(rafId); rafId = null; }
            },
            clearEffects() {
                particles.length = 0;
                floatingTexts.length = 0;
                heroSlashActive = false;
                activeEnemyVfx = null;
                enemyAlpha = 1;
                shakeTimer = 0;
            },
            syncFromState(state) {
                displayLevel = state.level;
                displayStage = state.stage;
                displayEnemy = state.enemy;
                displayHalfHearts = state.halfHearts;
                displayScore = state.score;
                displayStreak = state.streak;
                displayEnemyHp = getRemainingPhaseHp(displayEnemy, displayStage);
                displayPlayerName = state.practiceMode ? "PRACTICE" : state.playerName.toUpperCase();
                enemyAlpha = 1;
            },
            triggerHeroStrike(res) {
                const w = Math.max(640, canvas.width), h = Math.max(220, canvas.height);
                const ex = w * 0.72, ey = h * 0.56;
                displayScore += res.pointsEarned;
                displayStreak = res.currentStreak;
                displayEnemyHp = res.enemyDefeated ? 0 : Math.max(0, displayEnemyHp - 1);
                heroLunge = 1;
                heroSlashActive = true;
                heroSlashProg = 0;
                enemyFlash = 0.28;
                shakeTimer = 0.20;
                shakeMag = res.enemyDefeated ? 10 : 5;
                burst(ex, ey, "#66F0FF", "#FFE066", res.enemyDefeated ? 42 : 22, 220, 140);
                addFloatingText(
                    ex, ey - 48,
                    res.enemyDefeated ? `${res.enemyBefore.displayName.toUpperCase()} VANQUISHED!` : `STRIKE! +${res.pointsEarned}`,
                    res.enemyDefeated ? "#FFE066" : "#7CF5FF",
                    res.enemyDefeated ? 20 : 18
                );
                if (res.enemyDefeated) enemyAlpha = 0.15;
            },
            triggerEnemyStrike(res) {
                const w = Math.max(640, canvas.width), h = Math.max(220, canvas.height);
                const hx = w * 0.27, hy = h * 0.56;
                displayHalfHearts = res.halfHeartsAfter;
                displayStreak = 0;
                enemyLunge = 1;
                activeEnemyVfx = res.enemyBefore.attackVfx;
                enemyVfxProg = 0;
                heroFlash = 0.34;
                shakeTimer = 0.32;
                shakeMag = 5 + res.damageHalfHearts * 2.5;
                burst(hx, hy, "#FF445E", res.enemyBefore.auraHex, 30, 230, 190);
                addFloatingText(hx, hy - 52, `${res.damageFormatted} HP!`, "#FF576E", 22);
            }
        };
    }

    return {
        createTitleShowcase,
        createBattleArena
    };
})();
