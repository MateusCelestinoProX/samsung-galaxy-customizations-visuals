#!/bin/bash
cd "$(dirname "$0")"
pkill -f "mac_sync_server.py" 2>/dev/null || true
echo "Iniciando GlassWall Mac Bridge na porta 8765..."
/usr/bin/python3 mac_sync_server.py
