import sys,re,os,glob
m={}
for l in open(sys.argv[1],encoding='utf8'):
    p=l.rstrip('\n').split('\t')
    if p[0]=='c':
        k=re.split(r'[$/]',p[1])[-1]
        if k.startswith('class_'): m[k]=p[2]
    elif len(p)>4 and p[1] in ('m','f'):
        if p[3]!=p[4]: m[p[3]]=p[4]
def cls(x):
    return m.get(re.findall(r'class_\d+',x.group(0))[-1],x.group(0))
for f in glob.glob('src_1201/**/*.java',recursive=True):
    s=open(f,encoding='utf8').read()
    s=re.sub(r'(?:net\.minecraft\.)?\bclass_\d+(?:[.$]class_\d+)*',lambda x:cls(x).replace('/','.').replace('$','.'),s)
    s=re.sub(r'net/minecraft/class_\d+(?:\$class_\d+)*',cls,s)
    s=re.sub(r'\b(?:method|field|comp)_\d+',lambda x:m.get(x.group(0),x.group(0)),s)
    o=f.replace('src_1201','src/main/java',1)
    os.makedirs(os.path.dirname(o),exist_ok=True)
    open(o,'w',encoding='utf8').write(s)
