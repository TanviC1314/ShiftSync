import { useEffect, useState } from "react";
import { Card } from "@/components/ui/Card";
import { Button } from "@/components/ui/Button";
import { Input } from "@/components/ui/Input";
import { Spinner } from "@/components/ui/Spinner";
import { Alert } from "@/components/ui/Alert";
import { availabilityApi } from "@/api/availabilityApi";
import { extractErrorMessage } from "@/api/client";
import { DAY_LABELS, type AvailabilityDay } from "@/types/schedule";

function defaultDays(): AvailabilityDay[] {
  return DAY_LABELS.map((_, index) => ({
    dayOfWeek: index,
    startTime: "09:00",
    endTime: "17:00",
    unavailable: false
  }));
}

export function StaffAvailabilityPage() {
  const [days, setDays] = useState<AvailabilityDay[] | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState<string | null>(null);
  const [isSaving, setIsSaving] = useState(false);

  useEffect(() => {
    availabilityApi
      .mine()
      .then((result) => setDays(result.length === 7 ? result : defaultDays()))
      .catch(() => setError("Couldn't load your availability."));
  }, []);

  function updateDay(index: number, patch: Partial<AvailabilityDay>) {
    setDays((prev) => prev && prev.map((day, i) => (i === index ? { ...day, ...patch } : day)));
  }

  async function handleSave() {
    if (!days) return;
    setError(null);
    setSuccess(null);
    setIsSaving(true);
    try {
      await availabilityApi.updateMine(days);
      setSuccess("Your availability has been saved.");
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setIsSaving(false);
    }
  }

  return (
    <div className="flex flex-col gap-4">
      <h1 className="text-xl font-bold text-slate-900">Your weekly availability</h1>
      <p className="text-sm text-slate-500">Tell your manager which days you can work, and mark any days off.</p>

      {error && <Alert tone="error">{error}</Alert>}
      {success && <Alert tone="success">{success}</Alert>}

      {!days ? (
        <Spinner />
      ) : (
        <Card>
          <div className="flex flex-col divide-y divide-slate-100">
            {days.map((day, index) => (
              <div key={day.dayOfWeek} className="flex flex-wrap items-center gap-3 py-3">
                <span className="w-28 text-sm font-medium text-slate-700">{DAY_LABELS[day.dayOfWeek]}</span>
                <label className="flex items-center gap-2 text-sm text-slate-600">
                  <input
                    type="checkbox"
                    checked={day.unavailable}
                    onChange={(e) => updateDay(index, { unavailable: e.target.checked })}
                  />
                  Unavailable
                </label>
                {!day.unavailable && (
                  <div className="flex items-center gap-2">
                    <Input
                      type="time"
                      value={day.startTime ?? ""}
                      onChange={(e) => updateDay(index, { startTime: e.target.value })}
                    />
                    <span className="text-slate-400">to</span>
                    <Input
                      type="time"
                      value={day.endTime ?? ""}
                      onChange={(e) => updateDay(index, { endTime: e.target.value })}
                    />
                  </div>
                )}
              </div>
            ))}
          </div>
          <div className="mt-4 flex justify-end">
            <Button onClick={handleSave} isLoading={isSaving}>
              Save availability
            </Button>
          </div>
        </Card>
      )}
    </div>
  );
}
