# WSConnector

Connect to Minecraft servers served over WebSocket (e.g. Cloudflare tunnels)

Simply enter a valid WebSocket URL into the Server Address field (e.g. `wss://example.com`).

## Warning

If you add a WebSocket server to your server list, and then uninstall the mod, trying
to connect to these servers will cause the game to crash.

This mod conflicts with other mods that uses the server address for filenames. A patch
for Xaero's Minimap/World Map and MaLiLib mods are included.

## Comparison with Modflared

This mod can be used as a replacement for Modflared, unless your server uses Cloudflare
Access to restrict access to the server. Simply add the `wss://` prefix in front of the
server address, e.g. `wss://example.domain.net`.

WSConnector does not download and run cloudflared for you, instead connecting to the
server directly using Java libraries. Therefore, the mod is not restricted to Windows,
macOS and Linux.

## Server usage

This mod can be installed on servers, in which case the server now only accepts WebSocket
connections instead of TCP.

