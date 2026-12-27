
import Navbar from "../../components/layout/Navbar";
import Footer from "../../components/layout/Footer";

import HeroSection from "../../components/landing/HeroSection";
import FeatureSection from "../../components/landing/FeatureSection";

function LandingPage() {
  // Analytics data will be connected to the backend later.
  const dashboardData = null;

  return (
    <div className="min-h-screen flex flex-col bg-surface">
      <Navbar />

      <main className="flex-1">
        <HeroSection dashboardData={dashboardData} />

        <FeatureSection />
      </main>

      <Footer />
    </div>
  );
}

export default LandingPage;
