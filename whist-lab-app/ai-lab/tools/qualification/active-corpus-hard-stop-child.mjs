import fs from 'node:fs/promises';
import path from 'node:path';
import {curate} from '../corpus/whist-active-corpus.mjs';

const [archive, output, marker, declaredCap = '16'] = process.argv.slice(2);
if (!archive || !output || !marker) throw new Error('Expected archive, output and marker paths');
const maxGames = Number(declaredCap);
if (!Number.isSafeInteger(maxGames) || maxGames < 1) throw new Error('Expected a positive active-game cap');

const io = {
    ...fs,
    async open(file, ...options) {
        const handle = await fs.open(file, ...options);
        const parent = path.dirname(file);
        const stage = path.dirname(parent);
        if (path.basename(parent) === 'games' && path.basename(stage).startsWith('.' + path.basename(output) + '.pending-')) {
            const claimPath = output + '.publishing';
            const claimContent = await fs.readFile(claimPath, 'utf8');
            await fs.writeFile(marker, JSON.stringify({pid: process.pid, output, stage, stagedFile: file,
                claimPath, claimContent, maxGames, processPeakRssBytes: process.resourceUsage().maxRSS * 1024}));
            return {writeFile: async () => new Promise(() => setInterval(() => {}, 1000)),
                sync: () => handle.sync(), close: () => handle.close()};
        }
        return handle;
    }
};

await curate(archive, output, {maxGames}, {io});
