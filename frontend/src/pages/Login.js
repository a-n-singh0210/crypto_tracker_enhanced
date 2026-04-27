import { useState, useEffect } from "react";
import { login, register } from "../services/api";

export default function Login({ setUser }) {
  const [username, setUsername] = useState("");
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [isRegister, setIsRegister] = useState(false);
  const [error, setError] = useState("");
  const [captcha, setCaptcha] = useState("");
  const [userCaptcha, setUserCaptcha] = useState("");

  const generateCaptcha = () => {
    const chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    let result = "";
    for (let i = 0; i < 6; i++) {
      result += chars.charAt(Math.floor(Math.random() * chars.length));
    }
    setCaptcha(result);
  };

  useEffect(() => {
    generateCaptcha();
  }, []);

  const handleAction = async () => {
    setError("");
    
    // Basic Validation
    if (!username || !password || (isRegister && !email)) {
      setError("Please fill in all required fields");
      return;
    }

    // CAPTCHA Validation
    if (userCaptcha.toUpperCase() !== captcha) {
      setError("Invalid CAPTCHA code. Please try again.");
      generateCaptcha();
      setUserCaptcha("");
      return;
    }

    try {
      if (isRegister) {
        const res = await register({ username, email, password });
        if (res === "User registered successfully") {
          setIsRegister(false);
          setError("Registration successful! Please login.");
          generateCaptcha();
          setUserCaptcha("");
        } else {
          setError(res);
        }
      } else {
        const res = await login({ username, password });
        if (res === "Login successful") {
          setUser(username);
        } else {
          setError(res);
          generateCaptcha();
          setUserCaptcha("");
        }
      }
    } catch (err) {
      setError("An error occurred. Please try again.");
    }
  };

  return (
    <div className="flex items-center justify-center h-screen bg-gray-900">
      <div className="bg-gray-800 p-8 rounded-2xl w-96 shadow-2xl">
        <h2 className="text-4xl font-bold text-white mb-8 text-center" id="app-title">CryptoVault</h2>

        {error && (
          <div className="bg-red-500/10 border border-red-500 text-red-500 p-3 rounded-lg mb-4 text-sm" id="auth-error">
            {error}
          </div>
        )}

        <div className="space-y-4">
          <div>
            <label className="text-gray-400 text-sm mb-1 block">Username</label>
            <input
              id="login-username"
              className="w-full p-3 rounded-lg bg-gray-700 text-white border border-gray-600 focus:outline-none focus:ring-2 focus:ring-blue-500 transition-all"
              placeholder="Enter username"
              value={username}
              onChange={(e) => setUsername(e.target.value)}
            />
          </div>

          {isRegister && (
            <div>
              <label className="text-gray-400 text-sm mb-1 block">Gmail</label>
              <input
                id="login-email"
                type="email"
                className="w-full p-3 rounded-lg bg-gray-700 text-white border border-gray-600 focus:outline-none focus:ring-2 focus:ring-blue-500 transition-all"
                placeholder="example@gmail.com"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
              />
            </div>
          )}

          <div>
            <label className="text-gray-400 text-sm mb-1 block">Password</label>
            <input
              id="login-password"
              type="password"
              className="w-full p-3 rounded-lg bg-gray-700 text-white border border-gray-600 focus:outline-none focus:ring-2 focus:ring-blue-500 transition-all"
              placeholder="Enter password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
            />
          </div>

          {/* CAPTCHA SECTION */}
          <div className="pt-2">
            <label className="text-gray-400 text-sm mb-1 block">Security Check (CAPTCHA)</label>
            <div className="flex gap-2 items-center mb-2">
              <div 
                className="bg-gray-700 flex-1 h-12 rounded-lg flex items-center justify-center text-xl font-black tracking-[0.4em] text-blue-400 italic select-none shadow-inner"
                style={{ backgroundImage: 'linear-gradient(45deg, transparent 45%, rgba(255,255,255,0.05) 45%, rgba(255,255,255,0.05) 55%, transparent 55%)', backgroundSize: '10px 10px' }}
              >
                {captcha}
              </div>
              <button 
                onClick={generateCaptcha}
                className="p-3 bg-gray-700 rounded-lg text-gray-400 hover:text-white transition-colors"
                title="Refresh Captcha"
              >
                <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round"><path d="M21 12a9 9 0 1 1-9-9c2.52 0 4.93 1 6.74 2.74L21 8"/><path d="M21 3v5h-5"/></svg>
              </button>
            </div>
            <input
              id="login-captcha"
              className="w-full p-3 rounded-lg bg-gray-700 text-white border border-gray-600 focus:outline-none focus:ring-2 focus:ring-blue-500 transition-all"
              placeholder="Enter code above"
              value={userCaptcha}
              onChange={(e) => setUserCaptcha(e.target.value)}
            />
          </div>

          <button
            id="login-btn"
            onClick={handleAction}
            className="w-full bg-blue-600 p-3 rounded-lg text-white font-semibold hover:bg-blue-700 transition-all transform hover:scale-105 mt-4"
          >
            {isRegister ? "Register" : "Login"}
          </button>

          <p className="text-gray-400 text-center text-sm mt-4">
            {isRegister ? "Already have an account?" : "Don't have an account?"}{" "}
            <button
              id="toggle-auth"
              onClick={() => setIsRegister(!isRegister)}
              className="text-blue-500 hover:underline font-medium"
            >
              {isRegister ? "Login here" : "Register here"}
            </button>
          </p>
        </div>
      </div>
    </div>
  );
}