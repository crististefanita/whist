import json,sys

def profile(machine):
    if machine in ('X64','x86_64'):
        return {'simulator':'simulator','clang':'x86_64','flavor':'iphone64-simulator'}
    if machine in ('ARM64','arm64'):
        return {'simulator':'simulator64','clang':'arm64','flavor':'iphone64-simulator64'}
    raise ValueError('Unsupported native runner architecture: '+machine)

if __name__=='__main__':
    print(json.dumps(profile(sys.argv[1])))
