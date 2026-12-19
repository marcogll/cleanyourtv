# Wallpaper del Mi TV Stick (español + clima)

Tema mínimo para `tools/theme.sh`: solo activa la imagen de fondo. No sobrescribe `locale=es-419`,
`show_weather=true`, el dock (SmartTube, Plex, Spotify, Clima), la biblioteca de apps ni ninguna otra
clave de `launcher/app/src/main/res/values/config.xml`.

`wallpaper.jpg` es la imagen `4-block-wave-moon.webp` (5120x2880 WebP) reducida a 1920x1080 JPEG
para que el stick no tenga que decodificar 5120x2880 en cada inicio. La imagen fue aportada por quien
mantiene este fork; no se reclama otra licencia sobre ella.

Instalar en la TV:

```bash
TV_HOST=<ip-de-la-tv> tools/theme.sh mi-tv-stick-es-clima/wallpaper
```

Quitar el tema (vuelve al `config.xml` del launcher, sin borrar la imagen del repo):

```bash
TV_HOST=<ip-de-la-tv> tools/theme.sh --reset
```
