
function FeatureCard({ icon: Icon, title, description }) {
  return (
    <article className="h-full bg-surface border border-border rounded-md p-6 flex flex-col gap-3">
      <div className="w-10 h-10 rounded bg-primary-container text-primary flex items-center justify-center">
        <Icon size={20} strokeWidth={1.75} />
      </div>

      <h2 className="font-title text-title-md text-on-surface">
        {title}
      </h2>

      <p className="font-body text-body-md text-text-secondary text-pretty">
        {description}
      </p>
    </article>
  );
}

export default FeatureCard;
