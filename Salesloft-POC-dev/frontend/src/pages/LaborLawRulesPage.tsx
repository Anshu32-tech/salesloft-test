import { useState, useEffect } from 'react';
import LaborLawRuleTable from '../components/LaborLawRuleTable';
import LaborLawRuleForm from '../components/LaborLawRuleForm';
import LaborLawRuleUploadModal from '../components/LaborLawRuleUploadModal';
import {
  getLaborLawRules,
  createLaborLawRule,
  updateLaborLawRule,
} from '../api/laborLawRuleApi';
import {
  LaborLawRuleResponse,
  LaborLawRuleCreateRequest,
  LaborLawRuleUpdateRequest,
  LaborLawRuleFilters,
} from '../types/laborLawRule.types';

function LaborLawRulesPage() {
  const [rules, setRules] = useState<LaborLawRuleResponse[]>([]);
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [showForm, setShowForm] = useState(false);
  const [editingRule, setEditingRule] = useState<LaborLawRuleResponse | undefined>(undefined);
  const [showUploadModal, setShowUploadModal] = useState(false);
  const [isSaving, setIsSaving] = useState(false);

  const [filters, setFilters] = useState<LaborLawRuleFilters>({
    page: 0,
    size: 20,
  });

  const [pagination, setPagination] = useState({
    page: 0,
    size: 20,
    totalElements: 0,
    totalPages: 0,
  });

  useEffect(() => {
    fetchRules();
  }, [filters]);

  const fetchRules = async () => {
    setIsLoading(true);
    setError(null);

    try {
      const response = await getLaborLawRules(filters);
      setRules(response.content);
      setPagination({
        page: response.page,
        size: response.size,
        totalElements: response.totalElements,
        totalPages: response.totalPages,
      });
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to load labor law rules');
    } finally {
      setIsLoading(false);
    }
  };

  const handleCreate = () => {
    setEditingRule(undefined);
    setShowForm(true);
  };

  const handleEdit = (rule: LaborLawRuleResponse) => {
    setEditingRule(rule);
    setShowForm(true);
  };

  const handleFormSubmit = async (data: LaborLawRuleCreateRequest | LaborLawRuleUpdateRequest) => {
    setIsSaving(true);
    setError(null);

    try {
      if (editingRule) {
        await updateLaborLawRule(editingRule.id, data as LaborLawRuleUpdateRequest);
      } else {
        await createLaborLawRule(data as LaborLawRuleCreateRequest);
      }
      setShowForm(false);
      setEditingRule(undefined);
      fetchRules();
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to save labor law rule');
      throw err;
    } finally {
      setIsSaving(false);
    }
  };

  const handleFormCancel = () => {
    setShowForm(false);
    setEditingRule(undefined);
  };

  const handleUploadComplete = () => {
    fetchRules();
  };

  const handleFilterChange = (field: keyof LaborLawRuleFilters, value: string | number) => {
    setFilters((prev) => ({
      ...prev,
      [field]: value || undefined,
      page: 0,
    }));
  };

  const handlePageChange = (newPage: number) => {
    setFilters((prev) => ({ ...prev, page: newPage }));
  };

  return (
    <div style={styles.container}>
      <div style={styles.header}>
        <div>
          <h1 style={styles.title}>Labor Law Rules</h1>
          <p style={styles.subtitle}>
            Manage labor law rules that influence roster generation and publish compliance
          </p>
        </div>
        <div style={styles.headerActions}>
          <button
            onClick={() => setShowUploadModal(true)}
            style={styles.uploadButton}
            aria-label="Upload labor law rules in bulk"
          >
            Upload Rules
          </button>
          <button
            onClick={handleCreate}
            style={styles.createButton}
            aria-label="Create new labor law rule"
          >
            + Create Rule
          </button>
        </div>
      </div>

      {error && (
        <div style={styles.errorBanner} role="alert">
          <p style={styles.errorText}>{error}</p>
          <button
            onClick={() => setError(null)}
            style={styles.errorClose}
            aria-label="Dismiss error"
          >
            ✕
          </button>
        </div>
      )}

      {showForm && (
        <div style={styles.formSection}>
          <h2 style={styles.formTitle}>
            {editingRule ? 'Edit Labor Law Rule' : 'Create New Labor Law Rule'}
          </h2>
          <LaborLawRuleForm
            rule={editingRule}
            onSubmit={handleFormSubmit}
            onCancel={handleFormCancel}
            isLoading={isSaving}
          />
        </div>
      )}

      <div style={styles.filtersSection}>
        <h3 style={styles.filtersTitle}>Filters</h3>
        <div style={styles.filtersGrid}>
          <div style={styles.filterGroup}>
            <label htmlFor="filter-facilityId" style={styles.filterLabel}>
              Facility ID
            </label>
            <input
              id="filter-facilityId"
              type="number"
              placeholder="Filter by facility"
              onChange={(e) => handleFilterChange('facilityId', parseInt(e.target.value) || '')}
              style={styles.filterInput}
            />
          </div>

          <div style={styles.filterGroup}>
            <label htmlFor="filter-region" style={styles.filterLabel}>
              Region
            </label>
            <input
              id="filter-region"
              type="text"
              placeholder="Filter by region"
              onChange={(e) => handleFilterChange('region', e.target.value)}
              style={styles.filterInput}
            />
          </div>

          <div style={styles.filterGroup}>
            <label htmlFor="filter-dateFrom" style={styles.filterLabel}>
              Effective Date From
            </label>
            <input
              id="filter-dateFrom"
              type="date"
              onChange={(e) => handleFilterChange('effectiveDateFrom', e.target.value)}
              style={styles.filterInput}
            />
          </div>

          <div style={styles.filterGroup}>
            <label htmlFor="filter-dateTo" style={styles.filterLabel}>
              Effective Date To
            </label>
            <input
              id="filter-dateTo"
              type="date"
              onChange={(e) => handleFilterChange('effectiveDateTo', e.target.value)}
              style={styles.filterInput}
            />
          </div>
        </div>
      </div>

      <LaborLawRuleTable rules={rules} onEdit={handleEdit} isLoading={isLoading} />

      {pagination.totalPages > 1 && (
        <div style={styles.pagination}>
          <button
            onClick={() => handlePageChange(pagination.page - 1)}
            disabled={pagination.page === 0}
            style={styles.paginationButton}
            aria-label="Previous page"
          >
            Previous
          </button>
          <span style={styles.paginationInfo}>
            Page {pagination.page + 1} of {pagination.totalPages} ({pagination.totalElements} total
            rules)
          </span>
          <button
            onClick={() => handlePageChange(pagination.page + 1)}
            disabled={pagination.page >= pagination.totalPages - 1}
            style={styles.paginationButton}
            aria-label="Next page"
          >
            Next
          </button>
        </div>
      )}

      <LaborLawRuleUploadModal
        isOpen={showUploadModal}
        onClose={() => setShowUploadModal(false)}
        onUploadComplete={handleUploadComplete}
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
    display: 'flex',
    justifyContent: 'space-between',
    alignItems: 'flex-start',
    marginBottom: '2rem',
    flexWrap: 'wrap' as const,
    gap: '1rem',
  },
  title: {
    fontSize: '1.875rem',
    fontWeight: '700' as const,
    color: '#111827',
    margin: '0 0 0.5rem 0',
  },
  subtitle: {
    fontSize: '0.875rem',
    color: '#6B7280',
    margin: 0,
  },
  headerActions: {
    display: 'flex',
    gap: '0.75rem',
  },
  uploadButton: {
    padding: '0.625rem 1.25rem',
    border: '1px solid #D1D5DB',
    borderRadius: '0.375rem',
    backgroundColor: 'white',
    color: '#374151',
    fontSize: '0.875rem',
    fontWeight: '500' as const,
    cursor: 'pointer',
  },
  createButton: {
    padding: '0.625rem 1.25rem',
    border: 'none',
    borderRadius: '0.375rem',
    backgroundColor: '#2563EB',
    color: 'white',
    fontSize: '0.875rem',
    fontWeight: '500' as const,
    cursor: 'pointer',
  },
  errorBanner: {
    display: 'flex',
    justifyContent: 'space-between',
    alignItems: 'center',
    padding: '1rem',
    backgroundColor: '#FEE2E2',
    border: '1px solid #FCA5A5',
    borderRadius: '0.375rem',
    marginBottom: '1.5rem',
  },
  errorText: {
    fontSize: '0.875rem',
    color: '#991B1B',
    margin: 0,
  },
  errorClose: {
    border: 'none',
    backgroundColor: 'transparent',
    fontSize: '1.25rem',
    color: '#991B1B',
    cursor: 'pointer',
    padding: '0.25rem',
  },
  formSection: {
    backgroundColor: 'white',
    padding: '1.5rem',
    borderRadius: '0.5rem',
    boxShadow: '0 1px 3px rgba(0,0,0,0.1)',
    marginBottom: '2rem',
  },
  formTitle: {
    fontSize: '1.25rem',
    fontWeight: '600' as const,
    color: '#111827',
    marginBottom: '1.5rem',
  },
  filtersSection: {
    backgroundColor: 'white',
    padding: '1.5rem',
    borderRadius: '0.5rem',
    boxShadow: '0 1px 3px rgba(0,0,0,0.1)',
    marginBottom: '1.5rem',
  },
  filtersTitle: {
    fontSize: '1rem',
    fontWeight: '600' as const,
    color: '#111827',
    marginBottom: '1rem',
  },
  filtersGrid: {
    display: 'grid',
    gridTemplateColumns: 'repeat(auto-fit, minmax(200px, 1fr))',
    gap: '1rem',
  },
  filterGroup: {
    display: 'flex',
    flexDirection: 'column' as const,
    gap: '0.5rem',
  },
  filterLabel: {
    fontSize: '0.875rem',
    fontWeight: '500' as const,
    color: '#374151',
  },
  filterInput: {
    padding: '0.5rem 0.75rem',
    border: '1px solid #D1D5DB',
    borderRadius: '0.375rem',
    fontSize: '0.875rem',
    outline: 'none',
  },
  pagination: {
    display: 'flex',
    justifyContent: 'center',
    alignItems: 'center',
    gap: '1rem',
    marginTop: '1.5rem',
    padding: '1rem',
    backgroundColor: 'white',
    borderRadius: '0.5rem',
    boxShadow: '0 1px 3px rgba(0,0,0,0.1)',
  },
  paginationButton: {
    padding: '0.5rem 1rem',
    border: '1px solid #D1D5DB',
    borderRadius: '0.375rem',
    backgroundColor: 'white',
    color: '#374151',
    fontSize: '0.875rem',
    fontWeight: '500' as const,
    cursor: 'pointer',
  },
  paginationInfo: {
    fontSize: '0.875rem',
    color: '#374151',
  },
};

export default LaborLawRulesPage;