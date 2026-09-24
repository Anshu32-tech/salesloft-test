import { LaborLawRuleResponse } from '../types/laborLawRule.types';

interface LaborLawRuleTableProps {
  rules: LaborLawRuleResponse[];
  onEdit: (rule: LaborLawRuleResponse) => void;
  isLoading?: boolean;
}

function LaborLawRuleTable({ rules, onEdit, isLoading = false }: LaborLawRuleTableProps) {
  const formatDate = (dateString: string) => {
    if (!dateString) return '';
    const date = new Date(dateString);
    return date.toLocaleDateString('en-US', {
      year: 'numeric',
      month: 'short',
      day: 'numeric',
    });
  };

  const formatDateTime = (dateString: string) => {
    if (!dateString) return '';
    const date = new Date(dateString);
    return date.toLocaleString('en-US', {
      year: 'numeric',
      month: 'short',
      day: 'numeric',
      hour: '2-digit',
      minute: '2-digit',
    });
  };

  if (isLoading) {
    return (
      <div style={styles.loadingContainer} role="status" aria-live="polite">
        <p>Loading labor law rules...</p>
      </div>
    );
  }

  if (rules.length === 0) {
    return (
      <div style={styles.emptyContainer} role="status">
        <p>No labor law rules found. Create your first rule to get started.</p>
      </div>
    );
  }

  return (
    <div style={styles.tableContainer}>
      <table style={styles.table} role="table">
        <thead>
          <tr>
            <th style={styles.th}>Facility ID</th>
            <th style={styles.th}>Region</th>
            <th style={styles.th}>Effective Date</th>
            <th style={styles.th}>Rule Type</th>
            <th style={styles.th}>Description</th>
            <th style={styles.th}>Created</th>
            <th style={styles.th}>Updated</th>
            <th style={styles.th}>Actions</th>
          </tr>
        </thead>
        <tbody>
          {rules.map((rule) => (
            <tr key={rule.id} style={styles.tr}>
              <td style={styles.td}>{rule.facilityId}</td>
              <td style={styles.td}>{rule.region}</td>
              <td style={styles.td}>
                <span style={styles.effectiveDateBadge}>
                  {formatDate(rule.effectiveDate)}
                </span>
              </td>
              <td style={styles.td}>
                <code style={styles.ruleTypeCode}>{rule.ruleType}</code>
              </td>
              <td style={styles.td}>
                {rule.description ? (
                  <span title={rule.description}>
                    {rule.description.length > 50
                      ? `${rule.description.substring(0, 50)}...`
                      : rule.description}
                  </span>
                ) : (
                  <span style={styles.emptyValue}>—</span>
                )}
              </td>
              <td style={styles.td}>
                <div style={styles.timestampCell}>
                  <div>{formatDateTime(rule.createdAt)}</div>
                  <div style={styles.actorText}>by {rule.createdBy}</div>
                </div>
              </td>
              <td style={styles.td}>
                {rule.updatedAt ? (
                  <div style={styles.timestampCell}>
                    <div>{formatDateTime(rule.updatedAt)}</div>
                    <div style={styles.actorText}>by {rule.updatedBy}</div>
                  </div>
                ) : (
                  <span style={styles.emptyValue}>—</span>
                )}
              </td>
              <td style={styles.td}>
                <button
                  onClick={() => onEdit(rule)}
                  style={styles.editButton}
                  aria-label={`Edit labor law rule for ${rule.region}`}
                >
                  Edit
                </button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

const styles = {
  tableContainer: {
    overflowX: 'auto' as const,
    backgroundColor: 'white',
    borderRadius: '0.5rem',
    boxShadow: '0 1px 3px rgba(0,0,0,0.1)',
  },
  table: {
    width: '100%',
    borderCollapse: 'collapse' as const,
    fontSize: '0.875rem',
  },
  th: {
    padding: '0.75rem 1rem',
    textAlign: 'left' as const,
    fontWeight: '600' as const,
    color: '#374151',
    backgroundColor: '#F9FAFB',
    borderBottom: '1px solid #E5E7EB',
  },
  tr: {
    borderBottom: '1px solid #E5E7EB',
  },
  td: {
    padding: '0.75rem 1rem',
    color: '#374151',
  },
  effectiveDateBadge: {
    display: 'inline-block',
    padding: '0.25rem 0.5rem',
    backgroundColor: '#DBEAFE',
    color: '#1E40AF',
    borderRadius: '0.25rem',
    fontSize: '0.75rem',
    fontWeight: '500' as const,
  },
  ruleTypeCode: {
    padding: '0.125rem 0.375rem',
    backgroundColor: '#F3F4F6',
    color: '#1F2937',
    borderRadius: '0.25rem',
    fontSize: '0.75rem',
    fontFamily: 'monospace',
  },
  timestampCell: {
    display: 'flex',
    flexDirection: 'column' as const,
    gap: '0.125rem',
  },
  actorText: {
    fontSize: '0.75rem',
    color: '#6B7280',
  },
  emptyValue: {
    color: '#9CA3AF',
  },
  editButton: {
    padding: '0.375rem 0.75rem',
    border: '1px solid #2563EB',
    borderRadius: '0.375rem',
    backgroundColor: 'white',
    color: '#2563EB',
    fontSize: '0.75rem',
    fontWeight: '500' as const,
    cursor: 'pointer',
  },
  loadingContainer: {
    padding: '2rem',
    textAlign: 'center' as const,
    backgroundColor: 'white',
    borderRadius: '0.5rem',
    boxShadow: '0 1px 3px rgba(0,0,0,0.1)',
  },
  emptyContainer: {
    padding: '2rem',
    textAlign: 'center' as const,
    backgroundColor: 'white',
    borderRadius: '0.5rem',
    boxShadow: '0 1px 3px rgba(0,0,0,0.1)',
    color: '#6B7280',
  },
};

export default LaborLawRuleTable;