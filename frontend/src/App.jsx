import { useEffect, useState } from 'react'
import { Landmark, LogOut, ArrowLeftRight, Wallet, History, ShieldCheck } from 'lucide-react'
import { api, getToken } from './api'

function App() {
  const [token, setToken] = useState(getToken())
  const [mode, setMode] = useState('login')
  const [form, setForm] = useState({ fullName: '', email: '', password: '' })
  const [account, setAccount] = useState(null)
  const [transactions, setTransactions] = useState([])
  const [transfer, setTransfer] = useState({ fromAccountId: '', toAccountId: '', amount: '', description: '' })
  const [message, setMessage] = useState('')
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)

  async function loadDashboard() {
    try {
      const [a, t] = await Promise.all([api.account(), api.transactions()])
      setAccount(a)
      setTransactions(t)
      setTransfer(v => ({ ...v, fromAccountId: String(a.id) }))
    } catch (e) {
      setError(e.message)
      if (e.message.toLowerCase().includes('unauthorized')) logout()
    }
  }

  useEffect(() => { if (token) loadDashboard() }, [token])

  function updateForm(e) { setForm({ ...form, [e.target.name]: e.target.value }) }

  async function submitAuth(e) {
    e.preventDefault(); setError(''); setMessage(''); setBusy(true)
    try {
      const result = mode === 'login' ? await api.login({ email: form.email, password: form.password }) : await api.register(form)
      localStorage.setItem('banking_token', result.token)
      setToken(result.token)
      setMessage(`Welcome, ${result.fullName}`)
    } catch (e) { setError(e.message) }
    finally { setBusy(false) }
  }

  function logout() {
    localStorage.removeItem('banking_token')
    setToken(null); setAccount(null); setTransactions([]); setMessage(''); setError('')
  }

  async function submitTransfer(e) {
    e.preventDefault(); setError(''); setMessage(''); setBusy(true)
    try {
      const result = await api.transfer({ ...transfer, amount: Number(transfer.amount), fromAccountId: Number(transfer.fromAccountId), toAccountId: Number(transfer.toAccountId) })
      setMessage(result.message)
      setTransfer(v => ({ ...v, amount: '', description: '' }))
      await loadDashboard()
    } catch (e) { setError(e.message) }
    finally { setBusy(false) }
  }

  if (!token) return (
    <main className="auth-page">
      <section className="auth-card">
        <div className="brand"><span className="brand-icon"><Landmark /></span><span>NovaBank</span></div>
        <p className="eyebrow">YOUR MONEY, MADE SIMPLE</p>
        <h1>{mode === 'login' ? 'Welcome back' : 'Create your account'}</h1>
        <p className="muted">Sign in to access your demo banking dashboard.</p>
        <form onSubmit={submitAuth} className="form">
          {mode === 'register' && <label>Full name<input name="fullName" value={form.fullName} onChange={updateForm} required minLength="2" /></label>}
          <label>Email address<input name="email" type="email" value={form.email} onChange={updateForm} required /></label>
          <label>Password<input name="password" type="password" value={form.password} onChange={updateForm} required minLength="8" /></label>
          <button disabled={busy}>{busy ? 'Please wait...' : mode === 'login' ? 'Sign in' : 'Create account'}</button>
        </form>
        <p className="switch">{mode === 'login' ? "New to NovaBank?" : 'Already have an account?'} <button className="text-button" onClick={() => { setMode(mode === 'login' ? 'register' : 'login'); setError('') }}>{mode === 'login' ? 'Create account' : 'Sign in'}</button></p>
        <p className="demo-note"><ShieldCheck size={15} /> Educational demo only — no real banking services.</p>
        {error && <p className="alert error">{error}</p>}
      </section>
    </main>
  )

  return (
    <div className="app-shell">
      <header className="topbar">
        <div className="brand"><span className="brand-icon"><Landmark /></span><span>NovaBank</span></div>
        <button className="logout" onClick={logout}><LogOut size={17} /> Sign out</button>
      </header>
      <main className="dashboard">
        <div className="welcome"><div><p className="eyebrow">CUSTOMER OVERVIEW</p><h1>Your dashboard</h1><p className="muted">A clear view of your demo account activity.</p></div><span className="secure"><ShieldCheck size={16}/> Secure session</span></div>
        {message && <p className="alert success">{message}</p>}
        {error && <p className="alert error">{error}</p>}
        <section className="balance-card">
          <div><p className="balance-label"><Wallet size={17}/> Available demo balance</p><h2>{account ? `${account.currency} ${Number(account.balance).toLocaleString('en-IN', { minimumFractionDigits: 2 })}` : 'Loading...'}</h2><p className="account-number">Account •••• {account?.accountNumber?.slice(-4) || '----'}</p></div>
          <div className="balance-mark"><Landmark size={36}/></div>
        </section>
        <div className="content-grid">
          <section className="panel">
            <div className="panel-title"><ArrowLeftRight/><div><h2>Demo transfer</h2><p className="muted">Transfer between accounts you own.</p></div></div>
            <form className="form" onSubmit={submitTransfer}>
              <label>From account<input value={account?.accountNumber || 'Loading...'} readOnly /></label>
              <label>Destination account ID<input type="number" value={transfer.toAccountId} onChange={e => setTransfer({...transfer, toAccountId: e.target.value})} placeholder="Enter another account ID" required /></label>
              <label>Amount (INR)<input type="number" min="0.01" step="0.01" value={transfer.amount} onChange={e => setTransfer({...transfer, amount: e.target.value})} required /></label>
              <label>Description (optional)<input value={transfer.description} onChange={e => setTransfer({...transfer, description: e.target.value})} maxLength="200" /></label>
              <p className="hint">Transfers are restricted to another demo account belonging to the same customer. Create a second account in the database to test this feature.</p>
              <button disabled={busy || !account}>Submit demo transfer</button>
            </form>
          </section>
          <section className="panel transactions">
            <div className="panel-title"><History/><div><h2>Recent transactions</h2><p className="muted">Your latest account activity.</p></div></div>
            {transactions.length === 0 ? <div className="empty">No transactions yet.</div> : <div className="table-wrap"><table><thead><tr><th>Details</th><th>Date</th><th>Amount</th></tr></thead><tbody>{transactions.map(t => <tr key={t.id}><td><strong>{t.type.replaceAll('_', ' ')}</strong><small>{t.description}</small></td><td>{new Date(t.createdAt).toLocaleDateString()}</td><td className={Number(t.amount) < 0 ? 'negative' : 'positive'}>{Number(t.amount).toLocaleString('en-IN', { style: 'currency', currency: 'INR' })}</td></tr>)}</tbody></table></div>}
          </section>
        </div>
      </main>
      <footer>NovaBank · Portfolio demonstration project · No real funds</footer>
    </div>
  )
}

export default App
