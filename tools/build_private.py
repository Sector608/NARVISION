"""Compila com chave própria local, sem gravá-la nos fontes ou em argumentos de processo."""
from pathlib import Path
import argparse, os, re, subprocess

root = Path(__file__).resolve().parents[1]
parser = argparse.ArgumentParser(description=__doc__)
parser.add_argument('--validate', action='store_true')
args = parser.parse_args()
key_file = root/'.local-secrets/tmdb-api-key.txt'
if not key_file.is_file():
    raise SystemExit('Crie o arquivo local da sua chave TMDB conforme o README. Não envie a chave ao Git.')
key = key_file.read_text(encoding='utf-8-sig').strip()
if not re.fullmatch(r'[0-9a-fA-F]{32}', key):
    raise SystemExit('A chave TMDB deve conter 32 caracteres hexadecimais; não use o token de leitura.')
env = os.environ.copy()
env['ORG_GRADLE_PROJECT_TMDB_API_KEY'] = key
env['TORBOX_API_KEY'] = ''
env['TORRENT_IT'] = ''
tasks = [':app:assembleDebug']
if args.validate:
    tasks += [':app:testDebugUnitTest', ':app:lintDebug']
wrapper = root/('gradlew.bat' if os.name == 'nt' else 'gradlew')
raise SystemExit(subprocess.run([str(wrapper), *tasks], cwd=root, env=env).returncode)
