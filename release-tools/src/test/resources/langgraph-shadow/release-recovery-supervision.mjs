import { spawn } from 'node:child_process';
import { realpath } from 'node:fs/promises';
import { fileURLToPath } from 'node:url';
import { assertExternalRunRoot } from './release-recovery-inputs.mjs';

export async function runSupervisedWorker(root, workerFile, workerArgs) {
  if (process.platform !== 'win32') throw new Error('RELEASE_RECOVERY_WINDOWS_REQUIRED');
  root = await realpath(root);
  await assertExternalRunRoot(root);
  const supervisor = fileURLToPath(new URL('./release-recovery-supervisor.ps1', import.meta.url));
  return new Promise((resolve, reject) => {
    const child = spawn('pwsh', ['-NoProfile', '-NonInteractive', '-File', supervisor,
      '-RunRoot', root, '-Node', process.execPath, '-Worker', workerFile], {
      cwd: root, windowsHide: true, stdio: ['pipe', 'inherit', 'inherit'],
      env: { ...process.env, WHIST_RELEASE_RECOVERY_WORKER: JSON.stringify(workerArgs) }
    });
    child.stdin.on('error', () => {});
    child.once('error', reject);
    child.once('close', (code) => resolve(code ?? 1));
  });
}
