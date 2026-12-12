"use client";

import { FormEvent, useCallback, useEffect, useState } from "react";

type Product = {
  id: string; serialNumber: string; name: string; brand?: string;
  model?: string; createdAt: string;
};
type Repair = {
  id: string; technicianName: string; diagnosis: string; workPerformed: string;
  parts: string[]; recordHash: string; createdAt: string;
};

const API = process.env.NEXT_PUBLIC_API_BASE_URL ?? "http://localhost:8080/api/v1";

async function request<T>(path: string, init?: RequestInit): Promise<T> {
  const response = await fetch(`${API}${path}`, {
    ...init, headers: { "Content-Type": "application/json", ...(init?.headers ?? {}) },
    cache: "no-store"
  });
  if (!response.ok) {
    const body = await response.json().catch(() => null);
    throw new Error(body?.message ?? `Request failed (${response.status})`);
  }
  return response.json();
}

export default function Home() {
  const [products, setProducts] = useState<Product[]>([]);
  const [selected, setSelected] = useState<Product | null>(null);
  const [repairs, setRepairs] = useState<Repair[]>([]);
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);
  const [serialNumber, setSerial] = useState("");
  const [name, setName] = useState("");
  const [brand, setBrand] = useState("");
  const [technicianName, setTech] = useState("");
  const [diagnosis, setDiagnosis] = useState("");
  const [workPerformed, setWork] = useState("");

  const loadProducts = useCallback(async () => {
    try { setProducts(await request<Product[]>("/products")); setError(""); }
    catch (e) { setError(e instanceof Error ? e.message : "Could not load products"); }
  }, []);

  useEffect(() => { void loadProducts(); }, [loadProducts]);

  async function selectProduct(product: Product) {
    setSelected(product);
    try { setRepairs(await request<Repair[]>(`/products/${product.id}/repairs`)); setError(""); }
    catch (e) { setError(e instanceof Error ? e.message : "Could not load repair history"); }
  }

  async function registerProduct(e: FormEvent) {
    e.preventDefault(); setBusy(true); setError("");
    try {
      const product = await request<Product>("/products", {
        method: "POST", body: JSON.stringify({ serialNumber, name, brand })
      });
      setSerial(""); setName(""); setBrand("");
      await loadProducts(); await selectProduct(product);
    } catch (e) { setError(e instanceof Error ? e.message : "Registration failed"); }
    finally { setBusy(false); }
  }

  async function addRepair(e: FormEvent) {
    e.preventDefault(); if (!selected) return;
    setBusy(true); setError("");
    try {
      await request<Repair>(`/products/${selected.id}/repairs`, {
        method: "POST",
        body: JSON.stringify({ technicianName, diagnosis, workPerformed, parts: [] })
      });
      setTech(""); setDiagnosis(""); setWork("");
      await selectProduct(selected);
    } catch (e) { setError(e instanceof Error ? e.message : "Repair submission failed"); }
    finally { setBusy(false); }
  }

  return (
    <main className="shell">
      <nav className="nav"><div className="brandmark">R<span>R</span></div><div><b>REPAIRROOT</b><small>THE TRUST LAYER FOR PHYSICAL PRODUCTS</small></div><span className="navtag">PRODUCT PASSPORT NETWORK</span></nav>
      <section className="hero">
        <div><p className="eyebrow">PRODUCT IDENTITY · REPAIR PROVENANCE · TRUST</p>
          <h1>Every product has a story.<br/><em>Make it verifiable.</em></h1>
          <p className="sub">A portable digital passport for product ownership, service history and repair evidence.</p>
        </div>
        <div className="hero-card"><span className="pulse"/> SYSTEM OVERVIEW <strong>{products.length.toString().padStart(2, "0")}</strong><small>REGISTERED PRODUCTS</small><div className="cardline"/></div>
      </section>

      {error && <div className="alert" role="alert">{error}</div>}
      <section className="workspace">
        <div className="panel">
          <div className="sectionhead"><div><p className="eyebrow">01 / REGISTER</p><h2>Create a passport</h2></div><span className="number">01</span></div>
          <form onSubmit={registerProduct} className="form">
            <label>Product name<input required maxLength={180} value={name} onChange={e => setName(e.target.value)} placeholder="Front Load Washing Machine"/></label>
            <label>Serial number<input required maxLength={120} value={serialNumber} onChange={e => setSerial(e.target.value)} placeholder="ACME-WM-2026-0001"/></label>
            <label>Brand<input maxLength={120} value={brand} onChange={e => setBrand(e.target.value)} placeholder="Manufacturer / brand"/></label>
            <button disabled={busy}> {busy ? "PROCESSING…" : "CREATE PRODUCT PASSPORT"} <span>↗</span></button>
          </form>
          <div className="note">A unique passport identity is created for each registered serial number.</div>
        </div>

        <div className="panel">
          <div className="sectionhead"><div><p className="eyebrow">02 / INVENTORY</p><h2>Product registry</h2></div><span className="number">02</span></div>
          <div className="productlist">
            {products.length === 0 && <p className="empty">No products registered yet. Create your first passport.</p>}
            {products.map(p => <button key={p.id} className={`productrow ${selected?.id === p.id ? "active" : ""}`} onClick={() => void selectProduct(p)}>
              <span className="producticon">◇</span><span className="productmeta"><b>{p.name}</b><small>{p.brand || "Unbranded"} · {p.serialNumber}</small></span><span className="chevron">↗</span>
            </button>)}
          </div>
        </div>
      </section>

      <section className="panel timeline">
        <div className="sectionhead"><div><p className="eyebrow">03 / SERVICE HISTORY</p><h2>{selected ? selected.name : "Select a product passport"}</h2></div><span className="number">03</span></div>
        {selected && <div className="passport"><span>SERIAL / {selected.serialNumber}</span><span>IDENTITY / {selected.id.slice(0, 8).toUpperCase()}</span><span>CREATED / {new Date(selected.createdAt).toLocaleDateString()}</span></div>}
        {selected && <form onSubmit={addRepair} className="repairform">
          <h3>Append a repair event</h3>
          <div className="formgrid">
            <label>Technician<input required value={technicianName} onChange={e => setTech(e.target.value)} placeholder="Technician name"/></label>
            <label>Diagnosis<input required value={diagnosis} onChange={e => setDiagnosis(e.target.value)} placeholder="What failed?"/></label>
            <label className="wide">Work performed<input required value={workPerformed} onChange={e => setWork(e.target.value)} placeholder="Describe the work completed"/></label>
          </div>
          <button disabled={busy}>{busy ? "SAVING…" : "ADD VERIFIED-TIMELINE ENTRY"} <span>↗</span></button>
        </form>}
        <div className="events">
          {repairs.map((r, i) => <article className="event" key={r.id}><div className="eventmarker">{String(i + 1).padStart(2, "0")}</div><div className="eventbody"><div className="eventtop"><b>{r.diagnosis}</b><time>{new Date(r.createdAt).toLocaleString()}</time></div><p>{r.workPerformed}</p><small>TECHNICIAN / {r.technicianName}</small><code>SHA-256 / {r.recordHash.slice(0, 24)}…</code></div></article>)}
          {selected && repairs.length === 0 && <p className="empty">No service events yet. The product's repair history starts here.</p>}
        </div>
      </section>
      <footer><span>REPAIRROOT © 2026</span><span>BUILT FOR TRACEABILITY. DESIGNED FOR TRUST.</span></footer>
    </main>
  );
}
