
import {
  MessageSquare,
  BrainCircuit,
  ChartNoAxesCombined,
} from "lucide-react";

import FeatureCard from "./FeatureCard";

function FeatureSection() {
  return (
    <section id="features" className="bg-surface py-16">
      <div className="max-w-6xl mx-auto px-4 sm:px-6 lg:px-8">

        <div className="grid grid-cols-1 md:grid-cols-3 gap-6 items-stretch">

          <FeatureCard
            icon={MessageSquare}
            title="Easy Feedback Collection"
            description="Share clean feedback forms with students, customers, or internal teams in seconds."
          />

          <FeatureCard
            icon={BrainCircuit}
            title="Smart Sentiment Analysis"
            description="Automatically group open-ended responses by tone and topic without manual tagging."
          />

          <FeatureCard
            icon={ChartNoAxesCombined}
            title="Actionable Insights"
            description="Spot recurring issues early and prioritize the improvements that matter most."
          />

        </div>
      </div>
    </section>
  );
}

export default FeatureSection;
