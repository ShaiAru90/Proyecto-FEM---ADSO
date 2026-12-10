import { NavLink, Outlet } from 'react-router-dom';

const links = [
  ['/', 'Inicio', '⌂'],
  ['/empleados', 'Empleados', '♙'],
  ['/afiliaciones', 'Afiliaciones', '＋'],
  ['/prestamos', 'Préstamos', '▣'],
  ['/firmas', 'Firma OTP', '◇'],
  ['/nomina', 'Nómina', '▤'],
  ['/actualizaciones', 'Actualización de datos', '↻'],
];

export default function Layout() {
  return (
    <div className="app-shell">
      <aside className="sidebar">
        <div className="brand">
          <span className="brand-mark">F</span>
          <div>
            <strong>Fondo FEM</strong>
            <small>Gestión de empleados</small>
          </div>
        </div>
        <nav aria-label="Navegación principal">
          {links.map(([to, label, icon]) => (
            <NavLink key={to} to={to} end={to === '/'}>
              <span className="nav-icon" aria-hidden="true">{icon}</span>
              <span>{label}</span>
            </NavLink>
          ))}
        </nav>
        <div className="sidebar-footer">
          <span className="profile-avatar" aria-hidden="true">AF</span>
          <span><strong>Administración FEM</strong>Coordinación</span>
        </div>
      </aside>
      <main className="main-content">
        <header className="topbar">
          <div>
            <span className="eyebrow">Administración</span>
            <h1>Fondo de Empleados FEM</h1>
          </div>
          <div className="topbar-tools">
            <label className="top-search">
              <span aria-hidden="true">⌕</span>
              <input type="search" aria-label="Buscar" placeholder="Buscar empleado o préstamo..." />
            </label>
            <span className="connection-indicator">Panel de gestión</span>
            <span className="top-avatar" aria-label="Administración FEM">AF</span>
          </div>
        </header>
        <section className="page-content">
          <Outlet />
        </section>
      </main>
    </div>
  );
}
