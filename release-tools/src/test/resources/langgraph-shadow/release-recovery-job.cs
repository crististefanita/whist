using System;
using System.ComponentModel;
using System.Diagnostics;
using System.Runtime.InteropServices;
using System.Threading;
using System.Threading.Tasks;
using Microsoft.Win32.SafeHandles;

public sealed class ReleaseRecoveryJob : IDisposable
{
    private const int AlreadyExists = 183;
    private const uint KillOnClose = 0x2000;
    private const int BasicAccounting = 1;
    private const int ExtendedLimit = 9;
    private readonly SafeFileHandle handle;

    private ReleaseRecoveryJob(SafeFileHandle value)
    {
        handle = value;
    }

    public static Task WaitForOwnerExit()
    {
        return Task.Run(() => Console.OpenStandardInput().ReadByte());
    }

    public static ReleaseRecoveryJob Join(string name)
    {
        var clock = Stopwatch.StartNew();
        while (true)
        {
            SafeFileHandle created = CreateJobObject(IntPtr.Zero, name);
            int error = Marshal.GetLastWin32Error();
            if (created.IsInvalid)
            {
                created.Dispose();
                throw new Win32Exception(error, "RELEASE_RECOVERY_JOB_CREATE");
            }
            var job = new ReleaseRecoveryJob(created);
            try
            {
                if (error != AlreadyExists)
                {
                    job.SetFlags(KillOnClose);
                    using (var current = Process.GetCurrentProcess())
                        Check(AssignProcessToJobObject(created, current.Handle), "RELEASE_RECOVERY_JOB_ASSIGN");
                    return job;
                }

                // The caller already owns the workspace. Drain any retired process tree first.
                if (job.ActiveProcesses() != 0)
                {
                    job.Terminate();
                    job.WaitForCount(0, clock);
                }
            }
            catch
            {
                job.Dispose();
                throw;
            }
            job.Dispose();
            if (clock.ElapsedMilliseconds >= 10000)
                throw new InvalidOperationException("RELEASE_RECOVERY_PREVIOUS_JOB_BUSY");
            Thread.Sleep(50);
        }
    }

    public void Terminate()
    {
        Check(TerminateJobObject(handle, 1), "RELEASE_RECOVERY_JOB_TERMINATE");
    }

    public void Complete()
    {
        WaitForCount(1, Stopwatch.StartNew());
        SetFlags(0);
    }

    public void Dispose()
    {
        handle.Dispose();
    }

    private void WaitForCount(uint expected, Stopwatch clock)
    {
        while (ActiveProcesses() != expected)
        {
            if (clock.ElapsedMilliseconds >= 10000)
                throw new InvalidOperationException("RELEASE_RECOVERY_JOB_DRAIN_TIMEOUT");
            Thread.Sleep(50);
        }
    }

    private uint ActiveProcesses()
    {
        Accounting info;
        Check(QueryInformationJobObject(handle, BasicAccounting, out info,
            (uint)Marshal.SizeOf<Accounting>(), IntPtr.Zero), "RELEASE_RECOVERY_JOB_QUERY");
        return info.Active;
    }

    private void SetFlags(uint flags)
    {
        var limits = new Limits();
        limits.Basic.Flags = flags;
        Check(SetInformationJobObject(handle, ExtendedLimit, ref limits,
            (uint)Marshal.SizeOf<Limits>()), "RELEASE_RECOVERY_JOB_LIMITS");
    }

    private static void Check(bool success, string operation)
    {
        if (!success) throw new Win32Exception(Marshal.GetLastWin32Error(), operation);
    }

    [StructLayout(LayoutKind.Sequential)]
    private struct Accounting
    {
        public long User, Kernel, PeriodUser, PeriodKernel;
        public uint Faults, Total, Active, Terminated;
    }

    [StructLayout(LayoutKind.Sequential)]
    private struct BasicLimits
    {
        public long ProcessTime, JobTime;
        public uint Flags;
        public UIntPtr MinWorkingSet, MaxWorkingSet;
        public uint ProcessLimit;
        public UIntPtr Affinity;
        public uint Priority, Scheduling;
    }

    [StructLayout(LayoutKind.Sequential)]
    private struct Limits
    {
        public BasicLimits Basic;
        public ulong ReadOperations, WriteOperations, OtherOperations, ReadBytes, WriteBytes, OtherBytes;
        public UIntPtr ProcessMemory, JobMemory, PeakProcessMemory, PeakJobMemory;
    }

    [DllImport("kernel32.dll", CharSet = CharSet.Unicode, SetLastError = true)]
    private static extern SafeFileHandle CreateJobObject(IntPtr attributes, string name);

    [DllImport("kernel32.dll", SetLastError = true)]
    private static extern bool SetInformationJobObject(SafeFileHandle job, int type, ref Limits info, uint size);

    [DllImport("kernel32.dll", SetLastError = true)]
    private static extern bool QueryInformationJobObject(SafeFileHandle job, int type, out Accounting info, uint size, IntPtr returned);

    [DllImport("kernel32.dll", SetLastError = true)]
    private static extern bool AssignProcessToJobObject(SafeFileHandle job, IntPtr process);

    [DllImport("kernel32.dll", SetLastError = true)]
    private static extern bool TerminateJobObject(SafeFileHandle job, uint exitCode);
}
