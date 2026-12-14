import { useState } from 'react';
import { HolidayResponse } from '../types/holiday.types';

interface HolidayTableProps {
  holidays: HolidayResponse[];
  loading: boolean;
  onEdit: (holiday: HolidayResponse) => void;
  onDelete: (id: number) => void;
}

function HolidayTable({ holidays, loading, onEdit, onDelete }: HolidayTableProps) {
  const [activeOnly, setActiveOnly] = useState(false);
  const [searchTerm, setSearchTerm] = useState('');
  const normalizedSearch = searchTerm.trim().toLocaleLowerCase();
  const visibleHolidays = holidays.filter((holiday) => {
    const matchesActive = !activeOnly || holiday.is_currently_effective === true;
    const matchesSearch = !normalizedSearch || holiday.name.toLocaleLowerCase().includes(normalizedSearch);
    return matchesActive && matchesSearch;
  });

  if (loading) {
    return (
      <div style={styles.loadingContainer} role="status" aria-live="polite">
        <p>Loading holidays...</p>
      </div>
    );
  }

  return (
    <div>
      <div style={styles.filterControls}>
        <label style={styles.searchLabel}>
          Search holidays
          <input
            type="search"
            aria-label="Search holidays"
            value={searchTerm}
            onChange={(event) => setSearchTerm(event.target.value)}
            placeholder="Search by holiday name"
          />
        </label>
        <label style={styles.filterLabel}>
          <input type="checkbox" checked={activeOnly} onChange={(event) => setActiveOnly(event.target.checked)} />
          Show active holidays only
        </label>
      </div>
      {visibleHolidays.length === 0 ? (
        <div style={styles.emptyContainer} role="status">
          <p>{normalizedSearch
            ? 'No holidays match your search.'
            : activeOnly
              ? 'No active holidays found.'
              : 'No holiday entries found. Create a new holiday or adjust your filters.'}</p>
        </div>
      ) : (
        <div style={styles.tableContainer}>
          <table style={styles.table} role="table" aria-label="Holiday entries table">
        <thead>
          <tr>
            <th style={styles.th}>Name</th>
            <th style={styles.th}>Region</th>
            <th style={styles.th}>Facility ID</th>
            <th style={styles.th}>Effective From</th>
            <th style={styles.th}>Effective To</th>
            <th style={styles.th}>Status</th>
            <th style={styles.th}>Actions</th>
          </tr>
        </thead>
        <tbody>
          {visibleHolidays.map((holiday) => (
            <tr key={holiday.id} style={styles.tr}>
              <td style={styles.td}>{holiday.name}</td>
              <td style={styles.td}>{holiday.region}</td>
              <td style={styles.td}>{holiday.facility_id}</td>
              <td style={styles.td}>{holiday.effective_from}</td>
              <td style={styles.td}>{holiday.effective_to || 'N/A'}</td>
              <td style={styles.td}>
                {holiday.is_currently_effective ? (
                  <span style={styles.activeStatus} aria-label="Currently effective">
                    ✓ Active
                  </span>
                ) : (
                  <span style={styles.inactiveStatus} aria-label="Not currently effective">
                    Inactive
                  </span>
                )}
              </td>
              <td style={styles.td}>
                <button
                  style={styles.editButton}
                  onClick={() => onEdit(holiday)}
                  aria-label={`Edit holiday ${holiday.name}`}
                >
                  Edit
                </button>
                <button
                  style={styles.deleteButton}
                  onClick={() => onDelete(holiday.id)}
                  aria-label={`Delete holiday ${holiday.name}`}
                >
                  Delete
                </button>
              </td>
            </tr>
          ))}
          </tbody>
          </table>
        </div>
      )}
    </div>
  );
}

const styles = {
  filterControls: {
    display: 'flex',
    alignItems: 'end',
    gap: '16px',
    flexWrap: 'wrap' as const,
    marginBottom: '12px',
  },
  searchLabel: {
    display: 'flex',
    flexDirection: 'column' as const,
    gap: '4px',
  },
  filterLabel: {
    display: 'flex',
    alignItems: 'center',
    gap: '8px',
  },
  tableContainer: {
    overflowX: 'auto' as const,
    backgroundColor: 'white',
    borderRadius: '8px',
    boxShadow: '0 1px 3px rgba(0,0,0,0.1)',
  },
  table: {
    width: '100%',
    borderCollapse: 'collapse' as const,
    minWidth: '800px',
  },
  th: {
    padding: '12px',
    textAlign: 'left' as const,
    borderBottom: '2px solid #e5e7eb',
    fontWeight: 600,
    color: '#374151',
    backgroundColor: '#f9fafb',
  },
  tr: {
    borderBottom: '1px solid #e5e7eb',
  },
  td: {
    padding: '12px',
    color: '#6b7280',
  },
  activeStatus: {
    color: '#059669',
    fontWeight: 500,
  },
  inactiveStatus: {
    color: '#6b7280',
    fontWeight: 500,
  },
  editButton: {
    padding: '6px 12px',
    marginRight: '8px',
    backgroundColor: '#3b82f6',
    color: 'white',
    border: 'none',
    borderRadius: '4px',
    cursor: 'pointer',
    fontSize: '14px',
  },
  deleteButton: {
    padding: '6px 12px',
    backgroundColor: '#ef4444',
    color: 'white',
    border: 'none',
    borderRadius: '4px',
    cursor: 'pointer',
    fontSize: '14px',
  },
  loadingContainer: {
    padding: '2rem',
    textAlign: 'center' as const,
    backgroundColor: 'white',
    borderRadius: '8px',
    boxShadow: '0 1px 3px rgba(0,0,0,0.1)',
  },
  emptyContainer: {
    padding: '2rem',
    textAlign: 'center' as const,
    backgroundColor: 'white',
    borderRadius: '8px',
    boxShadow: '0 1px 3px rgba(0,0,0,0.1)',
    color: '#6b7280',
  },
};

export default HolidayTable;
