## Freelook opt-out example

A server-side Fabric mod that disables Freelook for every player who joins. It is the example from the main [README](../../README.md#server-opt-out).

### How it works
1. A Freelook client sends a `freelook:handshake` packet on join, if the server has registered that channel.
2. The server replies with `freelook:disable`.
3. The client turns Freelook off and shows "This server has disabled Freelook." until it disconnects.

Neither payload carries data, so a server only needs to register the two channel IDs and answer the handshake.
