import os, socket, struct, sys

def pkt(s, rid, typ, body):
    data = struct.pack('<ii', rid, typ) + body.encode() + b'\x00\x00'
    s.sendall(struct.pack('<i', len(data)) + data)

def recv(s):
    n = struct.unpack('<i', s.recv(4))[0]
    buf = b''
    while len(buf) < n:
        buf += s.recv(n - len(buf))
    rid, typ = struct.unpack('<ii', buf[:8])
    return rid, buf[8:-2].decode(errors='replace')

s = socket.create_connection(('localhost', int(os.environ.get('RCON_PORT', 25599))))
pkt(s, 1, 3, 'test')
recv(s)
cmds = sys.argv[1:] or [l.strip() for l in sys.stdin if l.strip() and not l.startswith('#')]
for i, c in enumerate(cmds):
    pkt(s, i + 2, 2, c)
    print('>', c, '|', recv(s)[1])
