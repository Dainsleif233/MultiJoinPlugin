# MultiJoin

[简体中文](README.md)

MultiJoin is a Velocity plugin that links a player's proxy-side identity with an external MultiJoin service. It provides player commands for requesting bind tokens, binding the current player to a token, and unbinding an existing MultiJoin profile.

## What It Does

- Requests a bind token for the current player.
- Binds the current player identity to a provided token.
- Unbinds a player by reading existing `multijoin` data from the player's GameProfile.
- Uses Velocity permissions to control bind and unbind access.

## Installation

1. Download the plugin jar.
2. Put the jar into the Velocity `plugins` directory.
3. Start Velocity once so the default configuration file is generated.
4. Edit `config.properties` in the plugin data directory.
5. Restart Velocity or reload the proxy.

Default configuration:

```properties
api=http://127.0.0.1:2268/bind
key=
```

`api` should point to the MultiJoin binding service endpoint. `key` should match the access key expected by that service.

## Commands

The plugin registers `multijoin` as the main command and `mj` as the command alias used by Velocity.

```text
/mj bind
/mj bind <token>
/mj unbind
```

`/mj bind` without arguments requests a token from the API and returns a clickable copy-to-clipboard token in chat. `/mj bind <token>` binds the current player to that token. `/mj unbind` removes the current player's existing MultiJoin binding.

## Permissions

```text
multijoin.bind
multijoin.unbind
```

Players need the matching permission before they can run the bind or unbind command.

## Notes

- This is a Velocity proxy plugin, not a Bukkit, Spigot, or Paper server plugin.
- `api` and `key` must be configured, otherwise commands will fail.
- Request parameters are currently appended directly to the URL, so token, key, and API values should use URL-safe characters.
- The binding service is expected to return specific status codes: `200` for a successful token response, and `204` for successful bind and unbind responses.
- Unbind requires a `multijoin` GameProfile property. If the player does not have that data, unbind will fail.

## License

This project is licensed under the [MIT License](LICENSE).
