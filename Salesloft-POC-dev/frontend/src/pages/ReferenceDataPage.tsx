import { useState } from 'react';
import HolidayTable from '../components/HolidayTable';
import HolidayForm from '../components/HolidayForm';
import HolidayUploadModal from '../components/HolidayUploadModal';
import { useHolidays } from '../hooks/useHolidays';
import { createHoliday, updateHoliday, deleteHoliday } from '../api/holidayApi';
import type { HolidayResponse, HolidayCreateRequest, HolidayUpdateRequest, HolidayFilters } from '../types/holiday.types';

function ReferenceDataPage() {
  const [showForm, setShowForm] = useState(false);
  const [showUploadModal, setShowUploadModal] = useState(false);
  const [editingHoliday, setEditingHoliday] = useState<HolidayResponse | null>(null);
  const [successMessage, setSuccessMessage] = useState<string | null>(null);
  const [filters, setFilters] = useState<HolidayFilters>({});

  const { holidays, loading, error, refetch, page, pageSize, total, setPage } = useHolidays(filters);

  const handleCreate = () => {
    setEditingHoliday(null);
    setShowForm(true);
  };

  const handleEdit = (holiday: HolidayResponse) => {
    setEditingHoliday(holiday);
    setShowForm(true);
  };

  const handleFormSubmit = async (data: HolidayCreateRequest | HolidayUpdateRequest) => {
    if (editingHoliday) {
      await updateHoliday(editingHoliday.id, data as HolidayUpdateRequest);
      setSuccessMessage('Holiday updated successfully');
    } else {
      await createHoliday(data as HolidayCreateRequest);
      setSuccessMessage('Holiday created successfully');
    }
    setShowForm(false);
    setEditingHoliday(null);
    refetch();
    setTimeout(() => setSuccessMessage(null), 3000);
  };

  const handleDelete = async (id: number) => {
    if (!confirm('Are you sure you want to delete this holiday entry?')) {
      return;
    }

    try {
      await deleteHoliday(id);
      setSuccessMessage('Holiday deleted successfully');
      refetch();
      setTimeout(() => setSuccessMessage(null), 3000);
    } catch (err) {
      alert(err instanceof Error ? err.message : 'Failed to delete holiday');
    }
  };

  const handleUploadSuccess = () => {
    setSuccessMessage('Holidays uploaded successfully');
    refetch();
    setTimeout(() => setSuccessMessage(null), 3000);
  };

  const handleFilterChange = (field: keyof HolidayFilters, value: string) => {
    setPage(0);
    setFilters((prev) => ({
      ...prev,
      [field]: value || undefined,
    }));
  };

  const clearFilters = () => {
    setPage(0);
    setFilters({});
  };

  const hasFilters = Object.values(filters).some((value) => value !== undefined && value !== '');

  return (
    <div style={styles.container}>
      <div style={styles.header}>
        <h1 style={styles.title}>Reference Data Management</h1>
        <p style={styles.subtitle}>Manage holiday entries for facilities and regions</p>
      </div>

      {successMessage && (
        <div style={styles.successBanner} role="alert" aria-live="polite">
          ✓ {successMessage}
        </div>
      )}

      {error && (
        <div style={styles.errorBanner} role="alert" aria-live="assertive">
          ⚠ {error}
          <button onClick={refetch} style={styles.retryButton}>
            Retry
          </button>
        </div>
      )}

      {!showForm && (
        <>
          <div style={styles.controls}>
            <div style={styles.filterGroup}>
              <input
                type="number"
                placeholder="Facility ID"
                value={filters.facility_id || ''}
                onChange={(e) => handleFilterChange('facility_id', e.target.value)}
                style={styles.filterInput}
                aria-label="Filter by facility ID"
              />
              <input
                type="text"
                placeholder="Region"
                value={filters.region || ''}
                onChange={(e) => handleFilterChange('region', e.target.value)}
                style={styles.filterInput}
                aria-label="Filter by region"
              />
              <input
                type="date"
                placeholder="Date From"
                value={filters.date_from || ''}
                onChange={(e) => handleFilterChange('date_from', e.target.value)}
                style={styles.filterInput}
                aria-label="Filter by date from"
              />
              <input
                type="date"
                placeholder="Date To"
                value={filters.date_to || ''}
                onChange={(e) => handleFilterChange('date_to', e.target.value)}
                style={styles.filterInput}
                aria-label="Filter by date to"
              />
              <button
                type="button"
                onClick={clearFilters}
                disabled={!hasFilters}
                style={styles.clearFiltersButton}
              >
                Clear filters
              </button>
            </div>
            <div style={styles.actionGroup}>
              <button onClick={handleCreate} style={styles.createButton}>
                + Create Holiday
              </button>
              <button onClick={() => setShowUploadModal(true)} style={styles.uploadButton}>
                ↑ Upload CSV
              </button>
            </div>
          </div>

          <HolidayTable
            holidays={holidays}
            loading={loading}
            onEdit={handleEdit}
            onDelete={handleDelete}
          />

          {total > pageSize && (
            <div style={styles.pagination}>
              <button
                onClick={() => setPage(Math.max(0, page - 1))}
                disabled={page === 0}
                style={styles.paginationButton}
                aria-label="Previous page"
              >
                Previous
              </button>
              <span style={styles.paginationInfo}>
                Page {page + 1} of {Math.ceil(total / pageSize)}
              </span>
              <button
                onClick={() => setPage(page + 1)}
                disabled={(page + 1) * pageSize >= total}
                style={styles.paginationButton}
                aria-label="Next page"
              >
                Next
              </button>
            </div>
          )}
        </>
      )}

      {showForm && (
        <div style={styles.formContainer}>
          <h2 style={styles.formTitle}>
            {editingHoliday ? 'Edit Holiday' : 'Create Holiday'}
          </h2>
          <HolidayForm
            initialData={editingHoliday || undefined}
            onSubmit={handleFormSubmit}
            onCancel={() => {
              setShowForm(false);
              setEditingHoliday(null);
            }}
            submitLabel={editingHoliday ? 'Update' : 'Create'}
          />
        </div>
      )}

      <HolidayUploadModal
        isOpen={showUploadModal}
        onClose={() => setShowUploadModal(false)}
        onSuccess={handleUploadSuccess}
        facilityId={filters.facility_id || 1}
        region={filters.region || 'DEFAULT'}
      />
    </div>
  );
}

const styles = {
  container: {
    padding: '2rem',
    maxWidth: '1400px',
    margin: '0 auto',
  },
  header: {
    marginBottom: '2rem',
  },
  title: {
    fontSize: '2rem',
    fontWeight: 700,
    color: '#111827',
    margin: '0 0 0.5rem 0',
  },
  subtitle: {
    fontSize: '1rem',
    color: '#6b7280',
    margin: 0,
  },
  successBanner: {
    padding: '1rem',
    backgroundColor: '#d1fae5',
    color: '#065f46',
    borderRadius: '8px',
    marginBottom: '1rem',
    display: 'flex',
    alignItems: 'center',
    gap: '0.5rem',
  },
  errorBanner: {
    padding: '1rem',
    backgroundColor: '#fee2e2',
    color: '#991b1b',
    borderRadius: '8px',
    marginBottom: '1rem',
    display: 'flex',
    alignItems: 'center',
    justifyContent: 'space-between',
  },
  retryButton: {
    padding: '4px 12px',
    backgroundColor: '#991b1b',
    color: 'white',
    border: 'none',
    borderRadius: '4px',
    cursor: 'pointer',
    fontSize: '14px',
  },
  controls: {
    display: 'flex',
    justifyContent: 'space-between',
    alignItems: 'flex-start',
    marginBottom: '1.5rem',
    gap: '1rem',
    flexWrap: 'wrap' as const,
  },
  filterGroup: {
    display: 'flex',
    gap: '0.5rem',
    flexWrap: 'wrap' as const,
    flex: 1,
  },
  filterInput: {
    padding: '8px 12px',
    border: '1px solid #d1d5db',
    borderRadius: '4px',
    fontSize: '14px',
    minWidth: '150px',
  },
  clearFiltersButton: {
    padding: '8px 12px',
    border: '1px solid #d1d5db',
    borderRadius: '4px',
    backgroundColor: 'white',
    color: '#374151',
    cursor: 'pointer',
    fontSize: '14px',
  },
  actionGroup: {
    display: 'flex',
    gap: '0.5rem',
  },
  createButton: {
    padding: '8px 16px',
    backgroundColor: '#3b82f6',
    color: 'white',
    border: 'none',
    borderRadius: '4px',
    cursor: 'pointer',
    fontSize: '14px',
    fontWeight: 500,
  },
  uploadButton: {
    padding: '8px 16px',
    backgroundColor: '#10b981',
    color: 'white',
    border: 'none',
    borderRadius: '4px',
    cursor: 'pointer',
    fontSize: '14px',
    fontWeight: 500,
  },
  formContainer: {
    backgroundColor: 'white',
    padding: '2rem',
    borderRadius: '8px',
    boxShadow: '0 1px 3px rgba(0,0,0,0.1)',
  },
  formTitle: {
    fontSize: '1.5rem',
    fontWeight: 600,
    color: '#111827',
    marginBottom: '1.5rem',
  },
  pagination: {
    display: 'flex',
    justifyContent: 'center',
    alignItems: 'center',
    gap: '1rem',
    marginTop: '1.5rem',
  },
  paginationButton: {
    padding: '8px 16px',
    backgroundColor: '#f3f4f6',
    color: '#374151',
    border: '1px solid #d1d5db',
    borderRadius: '4px',
    cursor: 'pointer',
    fontSize: '14px',
    fontWeight: 500,
  },
  paginationInfo: {
    fontSize: '14px',
    color: '#6b7280',
  },
};

export default ReferenceDataPage;
