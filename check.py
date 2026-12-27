import sys,zlib
packets=sys.stdin.read().splitlines()
assert len(packets)==(20*10+6+4)*3*8*3
for n,line in enumerate(packets):
 floor,m,s,hz,curve,packet=line.split()
 m,s,hz=map(int,(m,s,hz))
 a=list(map(int,curve))
 b=bytes.fromhex(packet)
 assert len(b)==78 and b[:4]==bytes([49,n%16*16,16,15])
 assert zlib.crc32(b'\xa2'+b[:-4])==int.from_bytes(b[-4:],'little')
 for side,offset in [(0,24),(2,13)]:
  active=s in (1,side)
  assert b[6-side//2]==(30*a[0] if active and m==18 else 0)
  t=b[offset:offset+11]
  if active and m not in (-1,18):
   assert int.from_bytes(t[1:3],'little') & ((1<<int(floor))-1)==0
  if not active or m in (-1,18):assert t==bytes([5])+bytes(10)
  elif m in (1,2):
   assert t[0]==37 and t[3]==max(a)-1
   indices=[i for i,x in enumerate(a) if x]
   assert int.from_bytes(t[1:3],'little')==2**min(indices)+2**(max(indices)+1)
  else:
   assert t[0]==(38 if hz else 33)
   assert int.from_bytes(t[1:3],'little')==sum(2**i for i,x in enumerate(a) if x)
   assert t[9]==hz
   assert int.from_bytes(t[3:7],'little')==sum((x-1)*8**i for i,x in enumerate(a) if x)
print(len(packets),'checks passed')
