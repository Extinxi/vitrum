"""Builds vitrum-1.1.1.jar with plain javac, without Gradle.

    python mod/build.py [path/to/OneClient/metadata]

Uses the Java kit, Minecraft and Fabric files that OneClient has already downloaded."""
import os, pathlib, shutil, subprocess, sys, tempfile
here = pathlib.Path(__file__).resolve().parent
meta = pathlib.Path(sys.argv[1] if len(sys.argv) > 1 else os.path.join(os.environ.get('APPDATA', ''), 'Polyfrost', 'OneClient', 'metadata'))
GAME = '26.4.1-0.20.1'
exe = '.exe' if os.name == 'nt' else ''
kits = sorted(meta.glob('java/*25*/*/bin/javac' + exe))
game = meta / 'versions' / GAME / (GAME + '.jar')
if not kits or not game.exists(): sys.exit('Could not find Java 25 and Minecraft 26.4.1 in ' + str(meta) + '. Start the game once in OneClient first.')
libs = [str(game)] + [str(p) for p in (meta / 'libraries').rglob('*.jar') if 'natives' not in p.name]
with tempfile.TemporaryDirectory() as t:
    out = pathlib.Path(t) / 'out'; out.mkdir()
    args = pathlib.Path(t) / 'args'      # too long for a command line on Windows
    args.write_text('\n'.join(['-proc:none', '-nowarn', '--release', '25', '-encoding', 'UTF-8', '-cp', '"' + os.pathsep.join(libs).replace('\\', '/') + '"', '-d', '"' + out.as_posix() + '"'] + ['"' + p.as_posix() + '"' for p in sorted((here / 'src').rglob('*.java'))]), encoding='utf-8')
    subprocess.run([str(kits[-1]), '@' + str(args)], check=True)
    shutil.copytree(here / 'res', out, dirs_exist_ok=True)
    for n in ('LICENSE.md', 'CREDITS.md'):
        if (here.parent / n).exists(): shutil.copy(here.parent / n, out / n)
    jar = here.parent / 'vitrum-1.1.1.jar'
    subprocess.run([str(kits[-1].with_name('jar' + exe)), '--create', '--file', str(jar), '-C', str(out), '.'], check=True)
print(jar.name, jar.stat().st_size, 'bytes')
