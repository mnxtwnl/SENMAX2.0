import glob, math, os, random, shutil
from PIL import Image, ImageDraw, ImageFilter

A = "app/src/main/assets"
os.makedirs(A + "/bg", exist_ok=True)
os.makedirs(A + "/fonts", exist_ok=True)
os.makedirs("app/src/main/res/mipmap-xxxhdpi", exist_ok=True)
W, H = 1080, 2400
random.seed(7)

def grad(c1, c2):
    img = Image.new("RGB", (W, H))
    d = ImageDraw.Draw(img)
    for y in range(H):
        t = y / H
        d.line([(0, y), (W, y)], fill=tuple(int(c1[i] + (c2[i] - c1[i]) * t) for i in range(3)))
    return img

def finish(img, name):
    noise = Image.effect_noise((W, H), 40).convert("RGB")
    img = Image.blend(img, noise, 0.07)
    img.save(f"{A}/bg/{name}.png", optimize=False)

def hexgrid(img, col):
    d = ImageDraw.Draw(img)
    r = 70
    for row in range(-1, H // 105 + 2):
        for c in range(-1, W // 121 + 2):
            x = c * r * 1.73 + (r * 0.865 if row % 2 else 0)
            y = row * r * 1.5
            pts = [(x + r * math.cos(math.radians(60 * k + 30)), y + r * math.sin(math.radians(60 * k + 30))) for k in range(6)]
            d.polygon(pts, outline=col)
    return img

def stripes(img, col):
    d = ImageDraw.Draw(img)
    for i in range(-H, W + H, 90):
        d.line([(i, 0), (i - H // 2, H)], fill=col, width=18)
    return img

def rings(img, col):
    d = ImageDraw.Draw(img)
    for r in range(80, 1800, 95):
        d.ellipse([W // 2 - r, H // 2 - r, W // 2 + r, H // 2 + r], outline=col, width=5)
    return img

def stars(img):
    d = ImageDraw.Draw(img)
    for _ in range(900):
        x, y = random.randrange(W), random.randrange(H)
        s = random.choice([1, 1, 2, 3])
        v = random.randint(140, 255)
        d.ellipse([x, y, x + s, y + s], fill=(v, v, 255))
    return img.filter(ImageFilter.GaussianBlur(0.6))

def glow(img, col):
    g = Image.new("RGB", (W, H), (0, 0, 0))
    ImageDraw.Draw(g).ellipse([W // 2 - 520, 420, W // 2 + 520, 1460], fill=col)
    g = g.filter(ImageFilter.GaussianBlur(220))
    return Image.blend(img, Image.composite(g, img, g.convert("L")), 0.55)

finish(glow(hexgrid(grad((4, 14, 8), (10, 60, 24)), (40, 160, 60)), (20, 120, 40)), "bg0")
finish(glow(stripes(grad((18, 4, 4), (90, 10, 14)), (140, 30, 30)), (150, 30, 30)), "bg1")
finish(glow(rings(grad((3, 8, 22), (6, 40, 90)), (30, 100, 190)), (20, 90, 200)), "bg2")
finish(glow(stars(grad((10, 4, 24), (50, 14, 80))), (110, 40, 170)), "bg3")

# icono original: reloj alienigena verde
S = 512
ic = Image.new("RGB", (S, S), (8, 10, 8))
d = ImageDraw.Draw(ic)
for r, c in [(230, (20, 60, 20)), (200, (57, 255, 20)), (178, (6, 12, 6))]:
    d.ellipse([S // 2 - r, S // 2 - r, S // 2 + r, S // 2 + r], fill=c)
d.polygon([(150, 120), (362, 120), (256, 256)], fill=(57, 255, 20))
d.polygon([(150, 392), (362, 392), (256, 256)], fill=(57, 255, 20))
d.ellipse([236, 236, 276, 276], fill=(6, 12, 6))
ic.resize((192, 192), Image.LANCZOS).save("app/src/main/res/mipmap-xxxhdpi/ic_launcher.png")

# fuentes
def find(names):
    files = glob.glob("/usr/share/fonts/**/*.ttf", recursive=True) + glob.glob(os.path.expanduser("~/.fonts/**/*.ttf"), recursive=True)
    for n in names:
        for f in files:
            if n.lower() in os.path.basename(f).lower():
                return f
    return None

for out, names in (("title", ["Oswald", "Lobster", "DejaVuSans-Bold"]), ("body", ["Oswald", "DejaVuSans-Bold", "DejaVuSans"])):
    f = find(names)
    if f:
        shutil.copy(f, f"{A}/fonts/{out}.ttf")
        print("fuente", out, "->", f)
    else:
        print("sin fuente", out)
