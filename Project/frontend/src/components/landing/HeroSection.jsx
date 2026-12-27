
import { Link } from "react-router-dom";
import { ArrowRight } from "lucide-react";
import DashboardPreview from "./DashboardPreview";

function HeroSection({ dashboardData }) {
  return (
    <section
      id="about"
      className="bg-surface-subtle border-b border-border py-14 lg:py-20"
    >
      <div className="max-w-6xl mx-auto px-4 sm:px-6 lg:px-8 grid grid-cols-1 lg:grid-cols-12 gap-12 items-center">

        {/* Hero Content */}
        <div className="lg:col-span-6 flex flex-col items-start gap-6">
          <h1 className="font-display text-display-lg-mobile md:text-display-lg text-on-surface text-balance">
            Turn Feedback Into Meaningful Insights.
          </h1>

          <p className="font-body text-body-lg text-text-secondary max-w-prose text-pretty">
            Collect feedback, understand opinions and discover what matters
            with AI-powered analysis.
          </p>

          {/* Call To Action */}
          <div className="flex flex-wrap items-center gap-3 pt-1">
            <Link
              to="/register"
              className="inline-flex items-center justify-center gap-2 px-5 py-2.5 rounded bg-primary text-on-primary hover:bg-primary-hover focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-primary focus-visible:ring-offset-2 transition-colors duration-state-change ease-state-change shrink-0"
            >
              <span className="font-label text-label-lg">
                Get Started
              </span>

              <ArrowRight size={16} strokeWidth={1.75} />
            </Link>

            <Link
              to="/login"
              className="inline-flex items-center justify-center gap-2 px-5 py-2.5 rounded bg-surface text-on-surface border border-border hover:bg-surface-subtle focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-primary focus-visible:ring-offset-2 transition-colors duration-state-change ease-state-change shrink-0"
            >
              <span className="font-label text-label-lg">
                Sign In
              </span>
            </Link>
          </div>
        </div>

        {/* Dashboard Preview */}
        <div className="lg:col-span-6">
          <DashboardPreview data={dashboardData} />
        </div>

      </div>
    </section>
  );
}

export default HeroSection;
