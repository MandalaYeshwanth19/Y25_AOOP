
import { Link } from "react-router-dom";
import { MessageSquare } from "lucide-react";

function Navbar() {
  return (
    <header className="sticky top-0 z-20 bg-surface border-b border-border">
      <div className="max-w-6xl mx-auto px-4 sm:px-6 lg:px-8 h-16 flex items-center justify-between gap-3 sm:gap-6">

        {/* Brand Logo */}
        <Link
          to="/"
          className="inline-flex items-center gap-2 sm:gap-2.5 shrink-0 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-primary rounded"
        >
          <span className="w-8 h-8 rounded bg-primary text-on-primary flex items-center justify-center shrink-0">
            <MessageSquare size={16} strokeWidth={2} />
          </span>

          <span className="font-headline text-title-md text-on-surface">
            FeedbackAI
          </span>
        </Link>

        {/* Navigation Links */}
        <nav
          aria-label="Primary"
          className="hidden md:flex items-center gap-8"
        >
          <Link
            to="/"
            className="font-label text-label-lg text-primary transition-colors duration-state-change"
          >
            Home
          </Link>

          <a
            href="#features"
            className="font-label text-label-lg text-text-secondary hover:text-on-surface transition-colors duration-state-change"
          >
            Features
          </a>

          <a
            href="#about"
            className="font-label text-label-lg text-text-secondary hover:text-on-surface transition-colors duration-state-change"
          >
            About
          </a>
        </nav>

        {/* Authentication Actions */}
        <div className="flex items-center gap-2 sm:gap-3 shrink-0">
          <Link
            to="/login"
            className="inline-flex items-center justify-center px-3 sm:px-4 py-2.5 rounded text-on-surface hover:bg-surface-subtle focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-primary transition-colors duration-state-change shrink-0"
          >
            <span className="font-label text-label-lg">
              Login
            </span>
          </Link>

          <Link
            to="/register"
            className="inline-flex items-center justify-center px-3.5 sm:px-5 py-2.5 rounded bg-primary text-on-primary hover:bg-primary-hover focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-primary focus-visible:ring-offset-2 transition-colors duration-state-change ease-state-change shrink-0"
          >
            <span className="font-label text-label-lg">
              Get Started
            </span>
          </Link>
        </div>

      </div>
    </header>
  );
}

export default Navbar;
