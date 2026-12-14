import { useEffect, useState } from "react";
import { useLocation, useParams } from "react-router-dom";
import { Button } from "../components/Button";
import "./Materias.css";

const API_BASE_URL = "http://localhost:8088/api";

export default function Materias({ planId }) {
  const params = useParams();
  const location = useLocation();
  const actualPlanId = planId ?? params.id ?? location.state?.planId ?? null;

  const [materias, setMaterias] = useState([]);
  const [loading, setLoading] = useState(false);
  const [newMateria, setNewMateria] = useState({ nombre: "", creditos: "" });
  const [seccionActiva, setSeccionActiva] = useState(null);
  const [note, setNote] = useState("");

  useEffect(() => {
    if (!actualPlanId) return;
    fetchMaterias();
  }, [actualPlanId]);

  const fetchMaterias = async () => {
    try {
      setLoading(true);
      const res = await fetch(`${API_BASE_URL}/planes/${actualPlanId}/materias`);
      if (!res.ok) throw new Error("Error al obtener materias");
      const data = await res.json();
      const mapped = Array.isArray(data)
        ? data.map((m, idx) => ({
            id: m.idMateria ?? idx,
            nombre: m.nomMateria ?? m.nombre ?? "-",
            creditos: m.numCreditos ?? m.creditos ?? 0,
          }))
        : [];
      setMaterias(mapped);
      setNote("");
    } catch (e) {
      console.error(e);
      setNote("No se pudieron cargar materias.");
    } finally {
      setLoading(false);
    }
  };

  const handleCreateMateria = async () => {
    if (!newMateria.nombre.trim()) {
      setNote("Completa el nombre.");
      return;
    }
    const creditos = Number(newMateria.creditos);
    if (!Number.isInteger(creditos) || creditos <= 0) {
      setNote("Los créditos deben ser un número entero mayor que cero.");
      return;
    }
    try {
      const res = await fetch(`${API_BASE_URL}/materias`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          nomMateria: newMateria.nombre.trim(),
          numCreditos: creditos,
        }),
      });
      if (!res.ok) {
        const error = await res.json().catch(() => null);
        throw new Error(error?.message || "Error creando materia");
      }
      const created = await res.json();
      setNote("Materia creada.");

      if (actualPlanId) {
        const asRes = await fetch(`${API_BASE_URL}/planes/${actualPlanId}/materias/${created.idMateria}`, { method: "POST" });
        if (!asRes.ok) throw new Error("Error asignando materia al plan");
        setNote("Materia creada y asignada al plan.");
      }
      setNewMateria({ nombre: "", creditos: "" });
      fetchMaterias();
    } catch (e) {
      console.error(e);
      setNote(e.message || "Error al crear/asignar materia.");
    }
  };

  const handleRemoveMateriaFromPlan = async (idMateria) => {
    if (!window.confirm("Desasignar materia del plan?")) return;
    try {
      const res = await fetch(`${API_BASE_URL}/planes/${actualPlanId}/materias/${idMateria}`, { method: "DELETE" });
      if (!res.ok) throw new Error("Error desasignando materia");
      setNote("Materia desasignada");
      fetchMaterias();
    } catch (e) {
      console.error(e);
      setNote("Error al desasignar materia");
    }
  };

  if (!actualPlanId) {
    return (
      <div className="Materias page-placeholder">
        <h3>Materias</h3>
        <p>Selecciona un plan para ver y editar sus materias.</p>
      </div>
    );
  }

  return (
    <div className="Materias">
      <h3>Materias del plan</h3>
      {note && <div className="note">{note}</div>}
      {loading ? (
        <div>Cargando...</div>
      ) : (
        <div className="relations-list">
  {materias.length === 0 && <div>No hay materias asignadas</div>}
  {materias.map((m) => (
    <div key={m.id} className="relation-card materia-fila">
      <div className="relation-materia materia-titulo-fila">
        <span className="code mat-id">ID: {m.id}</span>
        <span className="name mat-nombre">{m.nombre}</span>
        <span className="materia-dato mat-creditos">{m.creditos} créditos</span>
        <button
          className="btn-del-small"
          onClick={() => handleRemoveMateriaFromPlan(m.id)}
          title="Desasignar materia"
        >
          ×
        </button>
      </div>
    </div>
  ))}
</div>)}
      <div className="create-materia">
        <h4 style={{ 
        color: 'var(--text-primary)'
      }}>Crear nueva materia</h4>
        <input
          style={{ 
            color: 'var(--text-primary)'
          }}
          placeholder="Nombre"
          value={newMateria.nombre}
          onChange={(e) => setNewMateria({ ...newMateria, nombre: e.target.value })}
        />
        <input
          type="number"
          style={{ 
            color: 'var(--text-primary)'
          }}
          placeholder="Créditos"
          value={newMateria.creditos}
          onChange={(e) => setNewMateria({ ...newMateria, creditos: e.target.value })}
        />
        <div className="create-actions">
          <Button variant="secondary" onClick={handleCreateMateria}>
          Crear</Button>
        </div>
      </div>
    </div>
  );
}
