export function LoadingSpinner() {
  return (
    <div className="flex flex-col items-center justify-center py-10">
      <div className="w-8 h-8 border-4 border-muted-border border-t-primary rounded-full animate-spin" />
      <p className="mt-3 text-secondary-text text-sm">Loading...</p>
    </div>
  );
}
