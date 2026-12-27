
import Navbar from "../layout/Navbar";
import Footer from "../layout/Footer";

function AuthLayout({ children }) {
  return (
    <div className="min-h-screen flex flex-col bg-surface-subtle">
      <Navbar />

      <main className="flex-1 flex items-center justify-center px-4 sm:px-6 py-12">
        {children}
      </main>

      <Footer />
    </div>
  );
}

export default AuthLayout;
