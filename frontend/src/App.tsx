import { useEffect, useState } from 'react'

const API = 'http://localhost:8080/api'
type Expense = { id:number; date:string; amount:number; vendorName:string; description:string; category:string; anomaly:boolean }
type Dashboard = { month:string; monthlyTotal:number; categoryTotals:Record<string,number>; topVendors:{vendorName:string;total:number}[]; anomalyCount:number; anomalies:Expense[] }
const money = (n:number) => new Intl.NumberFormat('en-IN',{style:'currency',currency:'INR'}).format(n)

export default function App() {
  const [expenses,setExpenses] = useState<Expense[]>([])
  const [dashboard,setDashboard] = useState<Dashboard | null>(null)
  const [month,setMonth] = useState(new Date().toISOString().slice(0,7))
  const [message,setMessage] = useState('')
  const [form,setForm] = useState({date:new Date().toISOString().slice(0,10),amount:'',vendorName:'',description:''})
  const [csv,setCsv] = useState<File | null>(null)
  const [busy,setBusy] = useState(false)

  async function load() {
    try {
      const [e,d] = await Promise.all([fetch(`${API}/expenses`),fetch(`${API}/dashboard?month=${month}`)])
      if (!e.ok || !d.ok) throw new Error('Could not load data. Is the Spring Boot backend running?')
      setExpenses(await e.json()); setDashboard(await d.json())
    } catch (err) { setMessage((err as Error).message) }
  }
  useEffect(()=>{ void load() },[month])

  async function addExpense(event:React.FormEvent) {
    event.preventDefault(); setBusy(true); setMessage('')
    try {
      const response = await fetch(`${API}/expenses`,{method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify({...form,amount:Number(form.amount)})})
      const data = await response.json()
      if (!response.ok) throw new Error(data.error || 'Unable to add expense')
      setForm({...form,amount:'',vendorName:'',description:''}); setMessage(`Expense saved under ${data.category}.`); await load()
    } catch(err) { setMessage((err as Error).message) } finally { setBusy(false) }
  }

  async function uploadCsv(event:React.FormEvent) {
    event.preventDefault()
    if (!csv) { setMessage('Choose a CSV file first.'); return }
    const body = new FormData(); body.append('file',csv); setBusy(true); setMessage('')
    try {
      const response = await fetch(`${API}/expenses/import`,{method:'POST',body})
      const data = await response.json()
      if (!response.ok) throw new Error(data.error || 'CSV import failed')
      setMessage(`Imported ${data.imported}; failed ${data.failed}. ${data.errors?.slice(0,3).join(' | ') || ''}`)
      setCsv(null); await load()
    } catch(err) { setMessage((err as Error).message) } finally { setBusy(false) }
  }

  return <main className="shell">
    <header><div><p className="eyebrow">PERSONAL FINANCE</p><h1>Expense Manager</h1><p className="muted">Track spending, understand patterns, catch unusual expenses.</p></div><div className="month"><label>Dashboard month</label><input type="month" value={month} onChange={e=>setMonth(e.target.value)}/></div></header>
    {message && <div className="notice">{message}</div>}
    <section className="stats">
      <article className="stat"><span>Monthly spend</span><strong>{money(dashboard?.monthlyTotal ?? 0)}</strong></article>
      <article className="stat"><span>Expenses recorded</span><strong>{expenses.length}</strong></article>
      <article className="stat warning"><span>Anomalies detected</span><strong>{dashboard?.anomalyCount ?? 0}</strong></article>
    </section>
    <section className="columns">
      <article className="panel"><h2>Add expense</h2><form onSubmit={addExpense} className="form">
        <label>Date<input required type="date" value={form.date} onChange={e=>setForm({...form,date:e.target.value})}/></label>
        <label>Amount (₹)<input required min="0.01" step="0.01" type="number" placeholder="450.00" value={form.amount} onChange={e=>setForm({...form,amount:e.target.value})}/></label>
        <label>Vendor name<input required placeholder="e.g. Swiggy" value={form.vendorName} onChange={e=>setForm({...form,vendorName:e.target.value})}/></label>
        <label>Description<input placeholder="What was this for?" value={form.description} onChange={e=>setForm({...form,description:e.target.value})}/></label>
        <button disabled={busy}>Save expense</button>
      </form></article>
      <article className="panel"><h2>Import CSV</h2><p className="muted">Upload multiple expenses in one go.</p><form onSubmit={uploadCsv} className="form">
        <label>CSV file<input type="file" accept=".csv,text/csv" onChange={e=>setCsv(e.target.files?.[0] ?? null)}/></label>
        <p className="hint">Required columns: date, amount, vendorName, description. Date format: YYYY-MM-DD.</p>
        <button disabled={busy}>Upload and import</button>
        <a href="/sample-expenses.csv" download>Download sample CSV</a>
      </form></article>
    </section>
    <section className="columns">
      <article className="panel"><h2>Monthly category totals</h2>{Object.entries(dashboard?.categoryTotals ?? {}).length===0?<p className="muted">No expenses for this month.</p>:Object.entries(dashboard!.categoryTotals).map(([name,total])=><div className="barrow" key={name}><span>{name}</span><div className="track"><i style={{width:`${Math.max(3,total/Math.max(...Object.values(dashboard!.categoryTotals))*100)}%`}}/></div><b>{money(total)}</b></div>)}</article>
      <article className="panel"><h2>Top 5 vendors</h2>{dashboard?.topVendors.length ? dashboard.topVendors.map((v,i)=><div className="vendor" key={v.vendorName}><span className="rank">{i+1}</span><span>{v.vendorName}</span><b>{money(v.total)}</b></div>):<p className="muted">No vendor data for this month.</p>}</article>
    </section>
    <section className="panel"><div className="section-head"><div><h2>Anomaly alerts</h2><p className="muted">Expenses greater than 3× the average of other expenses in their category.</p></div><span className="pill">{dashboard?.anomalyCount ?? 0} flagged</span></div>
      {dashboard?.anomalies.length ? <div className="table-wrap"><table><thead><tr><th>Date</th><th>Vendor</th><th>Category</th><th>Description</th><th>Amount</th></tr></thead><tbody>{dashboard.anomalies.map(e=><tr key={e.id}><td>{e.date}</td><td>{e.vendorName}</td><td>{e.category}</td><td>{e.description}</td><td className="amount">{money(e.amount)}</td></tr>)}</tbody></table></div>:<p className="muted">No anomalies detected.</p>}
    </section>
    <section className="panel"><h2>All expenses</h2><div className="table-wrap"><table><thead><tr><th>Date</th><th>Vendor</th><th>Category</th><th>Description</th><th>Amount</th><th>Status</th></tr></thead><tbody>{expenses.map(e=><tr key={e.id}><td>{e.date}</td><td>{e.vendorName}</td><td>{e.category}</td><td>{e.description}</td><td className="amount">{money(e.amount)}</td><td>{e.anomaly?<span className="flag">Anomaly</span>:<span className="normal">Normal</span>}</td></tr>)}</tbody></table>{!expenses.length&&<p className="muted">Your expenses will appear here.</p>}</div></section>
    <footer>Mini Expense Manager · React + TypeScript · Spring Boot · MySQL</footer>
  </main>
}
