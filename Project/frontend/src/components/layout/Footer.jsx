
import { Link } from "react-router-dom";

function Footer() {
  return (
    <footer className="bg-surface border-t border-border">
      <div className="max-w-6xl mx-auto px-4 sm:px-6 lg:px-8 py-6 flex flex-col sm:flex-row items-center justify-between gap-4">

        <div className="flex items-center gap-3">
          <span className="font-label text-label-lg text-on-surface">
            FeedbackAI
          </span>

          <span className="font-body text-body-sm text-text-secondary">
            © {new Date().getFullYear()} FeedbackAI. All rights reserved.
          </span>
        </div>

        <nav
          aria-label="Footer"
          className="flex items-center gap-6"
        >
          <Link
            to="/"
            className="font-body text-body-sm text-text-secondary hover:text-on-surface transition-colors duration-state-change"
          >
            Home
          </Link>

          <a
            href="#features"
            className="font-body text-body-sm text-text-secondary hover:text-on-surface transition-colors duration-state-change"
          >
            Features
          </a>

          <a
            href="#about"
            className="font-body text-body-sm text-text-secondary hover:text-on-surface transition-colors duration-state-change"
          >
            About
          </a>

          <Link
            to="/login"
            className="font-body text-body-sm text-text-secondary hover:text-on-surface transition-colors duration-state-change"
          >
            Sign In
          </Link>
        </nav>

      </div>
    </footer>
  );
}

export default Footer;
