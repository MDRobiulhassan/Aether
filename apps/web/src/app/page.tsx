import type { Job, JobStatus } from "@/types/job";

const sampleJobs: Job[] = [
  {
    id: "job_01",
    name: "process-order",
    status: "SUCCEEDED",
    workerId: "worker_01",
    createdAt: "2026-12-05T10:00:00Z",
    durationMs: 1240,
  },
  {
    id: "job_02",
    name: "generate-report",
    status: "RUNNING",
    workerId: "worker_02",
    createdAt: "2026-12-05T10:02:00Z",
  },
  {
    id: "job_03",
    name: "send-notification",
    status: "QUEUED",
    createdAt: "2026-12-05T10:04:00Z",
  },
];

function StatusLabel({ status }: { status: JobStatus }) {
  return (
    <span className="rounded-full border px-3 py-1 text-xs font-medium">
      {status}
    </span>
  );
}

export default function DashboardPage() {
  return (
    <main className="min-h-screen bg-slate-950 p-8 text-slate-100">
      <div className="mx-auto max-w-6xl space-y-8">
        <header>
          <p className="text-sm text-slate-400">AETHER / CONTROL PLANE</p>
          <h1 className="mt-2 text-3xl font-semibold">
            Infrastructure Overview
          </h1>
          <p className="mt-2 text-slate-400">
            Distributed execution and infrastructure management.
          </p>
        </header>

        <section className="grid gap-4 sm:grid-cols-3">
          {[
            ["Total Jobs", "128"],
            ["Active Workers", "04"],
            ["Successful Executions", "116"],
          ].map(([label, value]) => (
            <div key={label} className="rounded-xl border border-slate-800 p-5">
              <p className="text-sm text-slate-400">{label}</p>
              <p className="mt-3 text-3xl font-semibold">{value}</p>
            </div>
          ))}
        </section>

        <section className="rounded-xl border border-slate-800">
          <div className="border-b border-slate-800 p-5">
            <h2 className="text-lg font-medium">Recent Executions</h2>
            <p className="mt-1 text-sm text-slate-400">
              Illustrative data for the initial dashboard scaffold.
            </p>
          </div>

          <div className="divide-y divide-slate-800">
            {sampleJobs.map((job) => (
              <div
                key={job.id}
                className="flex flex-wrap items-center justify-between gap-4 p-5"
              >
                <div>
                  <p className="font-medium">{job.name}</p>
                  <p className="mt-1 text-xs text-slate-500">{job.id}</p>
                </div>
                <div className="flex items-center gap-4">
                  {job.workerId && (
                    <span className="text-xs text-slate-400">
                      {job.workerId}
                    </span>
                  )}
                  <StatusLabel status={job.status} />
                </div>
              </div>
            ))}
          </div>
        </section>
      </div>
    </main>
  );
}
