import { FormEvent, ReactNode, useState, useMemo } from 'react';

interface Field {
  name: string;
  label: string;
  type?: string;
  placeholder?: string;
  required?: boolean;
  options?: { label: string; value: string }[];
  multiple?: boolean;
}

interface SimpleFormProps {
  title: string;
  subtitle?: string;
  fields: Field[];
  submitLabel?: string;
  onSubmit: (values: Record<string, any>) => Promise<void>;
  children?: ReactNode;
}

export default function SimpleForm({ title, subtitle, fields, submitLabel = 'Submit', onSubmit, children }: SimpleFormProps) {
  const [values, setValues] = useState<Record<string, any>>(() => {
    const init: Record<string, any> = {};
    fields.forEach(f => {
      if (f.options && f.options.length > 0) {
        init[f.name] = f.multiple ? [] : f.options[0].value;
      }
    });
    return init;
  });
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  const [loading, setLoading] = useState(false);

  async function handleSubmit(e: FormEvent) {
    e.preventDefault();
    setError('');
    setSuccess('');
    setLoading(true);
    try {
      await onSubmit(values);
      setSuccess('Operation completed successfully.');
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Operation failed');
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="page fade-in">
      <header className="page-header">
        <h1>{title}</h1>
        {subtitle && <p className="subtitle">{subtitle}</p>}
      </header>
      <form className="form-card glass-panel" onSubmit={handleSubmit}>
        {fields.map((f) => (
          <label key={f.name}>
            {f.label}
            {f.options ? (
              f.multiple ? (
                <div className="checkbox-group" style={{ display: 'flex', flexDirection: 'column', gap: '8px', marginTop: '8px' }}>
                  {f.options.map((opt) => (
                    <label key={opt.value} className="checkbox-label" style={{ display: 'flex', alignItems: 'center', gap: '8px', fontWeight: 'normal' }}>
                      <input
                        type="checkbox"
                        value={opt.value}
                        checked={(values[f.name] || []).includes(opt.value)}
                        onChange={(e) => {
                          const current = values[f.name] || [];
                          if (e.target.checked) {
                            setValues({ ...values, [f.name]: [...current, opt.value] });
                          } else {
                            setValues({ ...values, [f.name]: current.filter((v: string) => v !== opt.value) });
                          }
                        }}
                      />
                      {opt.label}
                    </label>
                  ))}
                </div>
              ) : (
                <div className="select-wrapper">
                  <select
                    required={f.required ?? true}
                    value={values[f.name] ?? f.options[0]?.value ?? ''}
                    onChange={(e) => setValues({ ...values, [f.name]: e.target.value })}
                  >
                    {f.options.map((opt) => (
                      <option key={opt.value} value={opt.value}>{opt.label}</option>
                    ))}
                  </select>
                </div>
              )
            ) : (
              <input
                type={f.type ?? 'text'}
                placeholder={f.placeholder}
                required={f.required ?? true}
                value={values[f.name] ?? ''}
                onChange={(e) => setValues({ ...values, [f.name]: e.target.value })}
              />
            )}
          </label>
        ))}
        {children}
        {error && <div className="alert error fade-in">{error}</div>}
        {success && <div className="alert info fade-in">{success}</div>}
        <button type="submit" className="btn-primary" disabled={loading}>
          {loading ? <span className="spinner"></span> : submitLabel}
        </button>
      </form>
    </div>
  );
}

export function DataList({ title, items, columns }: { title: string; items: Record<string, unknown>[]; columns: string[] }) {
  const [search, setSearch] = useState('');
  const [page, setPage] = useState(1);
  const pageSize = 10;

  const filtered = useMemo(() => {
    if (!search) return items;
    const lower = search.toLowerCase();
    return items.filter(row => columns.some(c => String(row[c] ?? '').toLowerCase().includes(lower)));
  }, [items, search, columns]);

  const paginated = useMemo(() => {
    const start = (page - 1) * pageSize;
    return filtered.slice(start, start + pageSize);
  }, [filtered, page]);

  const totalPages = Math.ceil(filtered.length / pageSize) || 1;

  return (
    <div className="page fade-in">
      <header className="page-header flex-header">
        <h1>{title}</h1>
        <input 
          type="search" 
          placeholder="Search items..." 
          className="search-input"
          value={search} 
          onChange={(e) => { setSearch(e.target.value); setPage(1); }} 
        />
      </header>
      <div className="table-wrap glass-panel">
        <table>
          <thead><tr>{columns.map((c) => <th key={c}>{c}</th>)}</tr></thead>
          <tbody>
            {paginated.length === 0 ? (
              <tr><td colSpan={columns.length} className="empty">No data found.</td></tr>
            ) : paginated.map((row, i) => (
              <tr key={i} className="fade-in" style={{ animationDelay: `${i * 0.05}s` }}>
                {columns.map((c) => <td key={c}>{String(row[c] ?? '')}</td>)}
              </tr>
            ))}
          </tbody>
        </table>
      </div>
      {totalPages > 1 && (
        <div className="pagination">
          <button className="btn-secondary" disabled={page === 1} onClick={() => setPage(p => p - 1)}>Prev</button>
          <span>Page {page} of {totalPages}</span>
          <button className="btn-secondary" disabled={page === totalPages} onClick={() => setPage(p => p + 1)}>Next</button>
        </div>
      )}
    </div>
  );
}
