import fs from 'node:fs/promises';
import path from 'node:path';
import {composeBatches} from '../learning/whist-learning-batches.mjs';

const [source, corpus, protocolFile, phase, output, marker] = process.argv.slice(2);
if (![source, corpus, protocolFile, phase, output, marker].every(Boolean))
    throw new Error('Expected source, corpus, protocol, phase, output and marker paths');

const io = {
    ...fs,
    async open(file, ...options) {
        const handle = await fs.open(file, ...options);
        const parent = path.dirname(file);
        const stage = path.dirname(parent);
        if (path.basename(parent) === 'invocations' && path.basename(stage).startsWith('.' + path.basename(output) + '.pending-')) {
            const claimPath = output + '.publishing';
            const claimContent = await fs.readFile(claimPath, 'utf8');
            const claimStat = await fs.lstat(claimPath);
            await fs.writeFile(marker, JSON.stringify({pid: process.pid, source, corpus, output, stage,
                stagedFile: file, claimPath, claimContent, claimDev: claimStat.dev, claimIno: claimStat.ino}));
            return {writeFile: async () => new Promise(() => setInterval(() => {}, 1000)),
                sync: () => handle.sync(), close: () => handle.close()};
        }
        return handle;
    }
};

const protocol = JSON.parse(await fs.readFile(protocolFile, 'utf8'));
await composeBatches([source], corpus, protocol, phase, output, {io});
