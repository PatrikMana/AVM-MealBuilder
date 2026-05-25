// src/pages/Dashboard.jsx
import { useState, useEffect, useRef } from "react";
import { Link, useOutletContext, useNavigate } from "react-router-dom";
import { Sparkles, Calendar, Wine } from "lucide-react";
import { authFetch } from "../lib/auth.js";

const Dashboard = () => {
  const { menuOpen, panelWidth } = useOutletContext() || { menuOpen: false, panelWidth: 0 };
  const navigate = useNavigate();

  const [userId, setUserId] = useState(null);
  const [inventory, setInventory] = useState([]);
  const [query, setQuery] = useState("");
  const [suggestions, setSuggestions] = useState([]);
  const [showSuggestions, setShowSuggestions] = useState(false);
  const [error, setError] = useState(null);
  const [history, setHistory] = useState([]);
  const [historyLoading, setHistoryLoading] = useState(true);

  const searchDebounce = useRef(null);

  // Initial load: user, history, inventory
  useEffect(() => {
    authFetch("/auth/me")
      .then(r => r.ok ? r.json() : null)
      .then(async user => {
        if (!user?.id) { setHistoryLoading(false); return; }
        setUserId(user.id);

        const [historyRes, invRes] = await Promise.all([
          authFetch(`/search-history/${user.id}`).then(r => r.ok ? r.json() : []),
          authFetch(`/user-ingredients/${user.id}`).then(r => r.ok ? r.json() : []),
        ]);
        setHistory(Array.isArray(historyRes) ? historyRes : []);
        setInventory(Array.isArray(invRes) ? invRes : []);
      })
      .finally(() => setHistoryLoading(false));
  }, []);

  // Debounced real-time ingredient search
  useEffect(() => {
    clearTimeout(searchDebounce.current);
    const q = query.trim();
    if (!q) { setSuggestions([]); return; }
    searchDebounce.current = setTimeout(() => {
      authFetch(`/user-ingredients/search?query=${encodeURIComponent(q)}`)
        .then(r => r.ok ? r.json() : [])
        .then(list => setSuggestions(Array.isArray(list) ? list : []))
        .catch(() => setSuggestions([]));
    }, 200);
    return () => clearTimeout(searchDebounce.current);
  }, [query]);

  const rerunSearch = (h) => {
    navigate("/generate", { state: { rerun: {
      mode: "search",
      name: h.searchedTerm || undefined,
      alcoholic: h.type || undefined,
      glass: h.glass || undefined,
      category: h.category || undefined,
      budget: h.price ?? undefined,
    }}});
  };

  const addIngredient = async (ing) => {
    if (!userId) return;
    setError(null);

    if (inventory.some(i => i.ingredientId === ing.id)) {
      setError(`${ing.name} is already in your bar`);
      setTimeout(() => setError(null), 3000);
      return;
    }

    try {
      const res = await authFetch("/user-ingredients", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ userId, ingredientId: ing.id }),
      });
      if (!res.ok) throw new Error();
      const saved = await res.json();
      setInventory(prev => [...prev, saved]);
      setQuery("");
      setSuggestions([]);
      setShowSuggestions(false);
    } catch {
      setError("Failed to add ingredient");
      setTimeout(() => setError(null), 3000);
    }
  };

  const removeIngredient = async (record) => {
    try {
      const res = await authFetch(`/user-ingredients/${record.id}`, { method: "DELETE" });
      if (!res.ok && res.status !== 204) throw new Error();
      setInventory(prev => prev.filter(i => i.id !== record.id));
    } catch {
      setError("Failed to remove ingredient");
      setTimeout(() => setError(null), 3000);
    }
  };

  return (
    <div className="min-h-screen bg-zinc-950">
      <div className="flex">
        {/* Main Content */}
        <main
          className="flex-1 p-6 lg:p-12"
          style={{
            transform: menuOpen ? `translateX(${panelWidth / 2}px)` : "none",
            transition: "transform 300ms ease",
            willChange: "transform",
          }}
        >
          <div className="max-w-4xl mx-auto space-y-8">
            <div>
              <h1 className="text-4xl font-bold text-white mb-2">Dashboard</h1>
              <p className="text-zinc-400">
                Welcome back! Create your next amazing drink menu.
              </p>
            </div>

            {/* Generate New Drink Menu Card */}
            <div className="rounded-2xl border border-emerald-500/30 bg-emerald-500/5 p-6 backdrop-blur">
              <div className="mb-4">
                <h3 className="text-xl font-semibold text-white flex items-center gap-2 mb-2">
                  <Sparkles className="h-5 w-5 text-emerald-400" />
                  Generate New Drink Menu
                </h3>
                <p className="text-zinc-400">
                  Create a drink menu based on your bar ingredients and budget
                </p>
              </div>
              <Link to="/generate">
                <button className="inline-flex items-center justify-center gap-2 rounded-xl bg-emerald-600 px-6 py-3 text-base font-semibold text-white shadow-lg shadow-emerald-900/30 transition hover:bg-emerald-500">
                  <Sparkles className="h-4 w-4" />
                  Start Generating
                </button>
              </Link>
            </div>

            {/* Previous Generations History */}
            <div>
              <div className="flex items-center gap-2 mb-4">
                <Calendar className="h-5 w-5 text-emerald-500" />
                <h2 className="text-2xl font-bold text-white">Generation History</h2>
              </div>

              <div className="space-y-4">
                {historyLoading && (
                  <div className="text-center py-8 text-sm text-zinc-500">Loading history...</div>
                )}
                {!historyLoading && history.length === 0 && (
                  <div className="rounded-2xl border border-white/10 bg-zinc-900/40 p-6 text-center text-sm text-zinc-500">
                    No searches yet. <Link to="/generate" className="text-emerald-400 hover:text-emerald-300">Try generating one</Link>.
                  </div>
                )}
                {history.map((h) => (
                  <div key={h.id} className="rounded-2xl border border-white/10 bg-zinc-900/80 p-6 backdrop-blur hover:border-emerald-500/50 transition-colors">
                    <div className="flex items-start justify-between gap-4">
                      <div className="min-w-0 flex-1">
                        <h3 className="text-lg font-semibold text-white truncate">
                          {h.searchedTerm || "Filter search"}
                        </h3>
                        <div className="flex flex-wrap gap-1.5 mt-2">
                          {h.type && (
                            <span className="text-[11px] text-zinc-300 bg-zinc-800 rounded-md px-2 py-0.5">{h.type}</span>
                          )}
                          {h.glass && (
                            <span className="flex items-center gap-1 text-[11px] text-zinc-300 bg-zinc-800 rounded-md px-2 py-0.5">
                              <Wine className="h-3 w-3 text-zinc-500" />
                              {h.glass}
                            </span>
                          )}
                          {h.category && (
                            <span className="text-[11px] text-zinc-300 bg-zinc-800 rounded-md px-2 py-0.5">{h.category}</span>
                          )}
                        </div>
                      </div>
                      <div className="flex flex-col items-end gap-2 shrink-0">
                        {h.price != null && (
                          <div className="text-xs text-zinc-400">
                            Budget: <span className="text-white font-medium">{h.price} CZK</span>
                          </div>
                        )}
                        <button
                          onClick={() => rerunSearch(h)}
                          className="inline-flex items-center gap-1.5 rounded-lg bg-emerald-600 hover:bg-emerald-500 px-3 py-1.5 text-xs font-semibold text-white transition-colors"
                        >
                          <Sparkles className="h-3 w-3" />
                          Run again
                        </button>
                      </div>
                    </div>
                  </div>
                ))}
              </div>
            </div>
          </div>
        </main>

        {/* My Bar Sidebar - RIGHT SIDE */}
        <aside className="hidden lg:block w-80 border-l border-white/10 bg-zinc-900/50 min-h-screen">
          <div className="p-6 space-y-4">
            <div>
              <h2 className="text-2xl font-bold text-white mb-2">My Bar</h2>
              <p className="text-sm text-zinc-400">What you have at home</p>
            </div>

            {/* Search with autocomplete */}
            <div className="rounded-2xl border border-white/10 bg-zinc-900/80 p-4 backdrop-blur space-y-2 relative z-50">
              <input
                placeholder="Search ingredients"
                value={query}
                onChange={(e) => { setQuery(e.target.value); setShowSuggestions(true); }}
                onFocus={() => setShowSuggestions(true)}
                onBlur={() => setTimeout(() => setShowSuggestions(false), 200)}
                className="w-full rounded-xl border border-white/10 bg-zinc-800/60 px-4 py-2.5 text-white placeholder:text-zinc-500 focus:ring-2 focus:ring-emerald-500 focus:border-transparent"
              />

              {showSuggestions && suggestions.length > 0 && (
                <div className="absolute left-4 right-4 top-full mt-1 z-50 max-h-72 overflow-y-auto rounded-xl border border-white/10 bg-zinc-900 shadow-2xl">
                  {suggestions.map((s) => {
                    const alreadyAdded = inventory.some(i => i.ingredientId === s.id);
                    return (
                      <button
                        key={s.id}
                        disabled={alreadyAdded}
                        onMouseDown={() => !alreadyAdded && addIngredient(s)}
                        className="w-full flex items-center gap-3 px-3 py-2 text-left hover:bg-zinc-800 transition-colors disabled:opacity-40 disabled:cursor-not-allowed"
                      >
                        <img
                          src={s.imageSmall}
                          alt=""
                          className="h-8 w-8 object-contain shrink-0"
                          onError={(e) => { e.currentTarget.style.display = "none"; }}
                        />
                        <div className="flex-1 min-w-0">
                          <div className="text-sm text-white truncate">{s.name}</div>
                          {s.type && <div className="text-[10px] text-zinc-500 truncate">{s.type}</div>}
                        </div>
                        {alreadyAdded && <span className="text-[10px] text-emerald-400 shrink-0">Added</span>}
                      </button>
                    );
                  })}
                </div>
              )}

              {error && <div className="text-xs text-red-400 mt-1">{error}</div>}
            </div>

            {/* Inventory List */}
            <div className="space-y-2 max-h-[calc(100vh-300px)] overflow-y-auto">
              {inventory.length === 0 && (
                <div className="text-center py-8 text-sm text-zinc-500">
                  Your bar is empty. Search above to add ingredients.
                </div>
              )}
              {inventory.map((item) => (
                <div key={item.id} className="rounded-xl border border-white/10 bg-zinc-900/80 p-3 backdrop-blur">
                  <div className="flex items-center gap-3">
                    <img
                      src={`https://www.thecocktaildb.com/images/ingredients/${encodeURIComponent(item.ingredientName)}-Small.png`}
                      alt={item.ingredientName}
                      className="h-10 w-10 object-contain shrink-0"
                      onError={(e) => { e.currentTarget.style.display = "none"; }}
                    />
                    <div className="flex-1 min-w-0">
                      <p className="font-medium text-white truncate">{item.ingredientName}</p>
                    </div>
                    <button
                      className="text-zinc-400 hover:text-red-500 transition-colors p-1"
                      onClick={() => removeIngredient(item)}
                      aria-label="Remove item"
                    >
                      <svg width="15" height="15" viewBox="0 0 20 20" fill="none" stroke="currentColor" strokeWidth="2.5" strokeLinecap="round">
                        <line x1="4" y1="4" x2="16" y2="16" />
                        <line x1="16" y1="4" x2="4" y2="16" />
                      </svg>
                    </button>
                  </div>
                </div>
              ))}
            </div>
          </div>
        </aside>
      </div>
    </div>
  );
};

export default Dashboard;
