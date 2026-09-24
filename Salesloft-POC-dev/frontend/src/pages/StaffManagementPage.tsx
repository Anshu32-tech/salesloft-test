import { useState } from 'react'
import { useStaff } from '../hooks/useStaff'
import StaffCreateForm from '../components/StaffCreateForm'
import StaffEditForm from '../components/StaffEditForm'
import StaffDeactivateModal from '../components/StaffDeactivateModal'
import type { StaffCreateRequest, StaffResponse, StaffUpdateRequest } from '../types/staff.types'

function StaffManagementPage() {
  const { staff, isLoading, error, createStaff, listStaff, updateStaff, deactivateStaff } = useStaff()
  const [showCreateForm, setShowCreateForm] = useState(false)
  const [showEditForm, setShowEditForm] = useState(false)
  const [editingStaff, setEditingStaff] = useState<StaffResponse | null>(null)
  const [showDeactivateModal, setShowDeactivateModal] = useState(false)
  const [deactivatingStaffId, setDeactivatingStaffId] = useState<number | null>(null)
  const [searchTerm, setSearchTerm] = useState('')
  const [statusFilter, setStatusFilter] = useState('')
  const [successMessage, setSuccessMessage] = useState<string | null>(null)

  const handleCreateStaff = async (request: StaffCreateRequest) => {
    await createStaff(request)
    setShowCreateForm(false)
    setSuccessMessage('Staff member created successfully')
    setTimeout(() => setSuccessMessage(null), 5000)
  }

  const handleEditStaff = (staffMember: StaffResponse) => {
    setEditingStaff(staffMember)
    setShowEditForm(true)
  }

  const handleEditSubmit = async (staffId: number, updatedData: StaffUpdateRequest) => {
    await updateStaff(staffId, updatedData)
    setShowEditForm(false)
    setEditingStaff(null)
    setSuccessMessage('Staff member updated successfully')
    setTimeout(() => setSuccessMessage(null), 5000)
  }

  const handleDeactivateStaff = (staffId: number) => {
    setDeactivatingStaffId(staffId)
    setShowDeactivateModal(true)
  }

  const handleDeactivateConfirm = async (staffId: number) => {
    await deactivateStaff(staffId)
    setShowDeactivateModal(false)
    setDeactivatingStaffId(null)
    setSuccessMessage('Staff member deactivated successfully')
    setTimeout(() => setSuccessMessage(null), 5000)
  }

  const handleSearch = () => {
    listStaff({
      search: searchTerm || undefined,
      status: statusFilter || undefined
    })
  }

  const handleClearFilters = () => {
    setSearchTerm('')
    setStatusFilter('')
    listStaff()
  }

  const getStatusBadgeStyle = (status: string) => {
    const baseStyle = {
      padding: '0.25rem 0.75rem',
      borderRadius: '9999px',
      fontSize: '0.75rem',
      fontWeight: '500' as const
    }

    switch (status) {
      case 'ACTIVE':
        return { ...baseStyle, backgroundColor: '#d1fae5', color: '#065f46' }
      case 'INACTIVE':
        return { ...baseStyle, backgroundColor: '#fee2e2', color: '#991b1b' }
      case 'ON_LEAVE':
        return { ...baseStyle, backgroundColor: '#fef3c7', color: '#92400e' }
      default:
        return { ...baseStyle, backgroundColor: '#e5e7eb', color: '#374151' }
    }
  }

  if (showCreateForm) {
    return (
      <div style={styles.container}>
        <StaffCreateForm
          onSubmit={handleCreateStaff}
          onCancel={() => setShowCreateForm(false)}
          isLoading={isLoading}
        />
      </div>
    )
  }

  if (showEditForm && editingStaff) {
    return (
      <div style={styles.container}>
        <StaffEditForm
          staff={editingStaff}
          onSubmit={handleEditSubmit}
          onCancel={() => {
            setShowEditForm(false)
            setEditingStaff(null)
          }}
          isLoading={isLoading}
        />
      </div>
    )
  }

  return (
    <div style={styles.container}>
      <div style={styles.header}>
        <h1 style={styles.title}>Staff Management</h1>
        <button
          onClick={() => setShowCreateForm(true)}
          style={styles.addButton}
          aria-label="Add new staff member"
        >
          + Add Staff
        </button>
      </div>

      {successMessage && (
        <div style={styles.successBanner} role="alert">
          {successMessage}
        </div>
      )}

      <div style={styles.filterBar}>
        <input
          type="text"
          placeholder="Search by name or contact..."
          value={searchTerm}
          onChange={(e) => setSearchTerm(e.target.value)}
          style={styles.searchInput}
          aria-label="Search staff members"
        />
        <select
          value={statusFilter}
          onChange={(e) => setStatusFilter(e.target.value)}
          style={styles.filterSelect}
          aria-label="Filter by employment status"
        >
          <option value="">All Statuses</option>
          <option value="ACTIVE">Active</option>
          <option value="INACTIVE">Inactive</option>
          <option value="ON_LEAVE">On Leave</option>
        </select>
        <button
          onClick={handleSearch}
          style={styles.searchButton}
          aria-label="Apply filters"
        >
          Search
        </button>
        <button
          onClick={handleClearFilters}
          style={styles.clearButton}
          aria-label="Clear all filters"
        >
          Clear
        </button>
      </div>

      {error && (
        <div style={styles.errorBanner} role="alert">
          {error}
        </div>
      )}

      {isLoading && (
        <div style={styles.loadingContainer}>
          <div style={styles.loadingText}>Loading staff members...</div>
        </div>
      )}

      {!isLoading && staff.length === 0 && (
        <div style={styles.emptyState}>
          <p style={styles.emptyStateText}>No staff members yet</p>
          <p style={styles.emptyStateSubtext}>
            Click "Add Staff" to create your first staff member
          </p>
        </div>
      )}

      {!isLoading && staff.length > 0 && (
        <div style={styles.tableContainer}>
          <table style={styles.table} role="table">
            <thead>
              <tr style={styles.tableHeaderRow}>
                <th style={styles.tableHeader}>Name</th>
                <th style={styles.tableHeader}>Contact</th>
                <th style={styles.tableHeader}>Role</th>
                <th style={styles.tableHeader}>Employment Status</th>
                <th style={styles.tableHeader}>Scheduling Eligible</th>
                <th style={styles.tableHeader}>Created</th>
                <th style={styles.tableHeader}>Actions</th>
              </tr>
            </thead>
            <tbody>
              {staff.map((member) => (
                <tr key={member.id} style={styles.tableRow}>
                  <td style={styles.tableCell}>{member.name}</td>
                  <td style={styles.tableCell}>{member.contact}</td>
                  <td style={styles.tableCell}>{member.role}</td>
                  <td style={styles.tableCell}>
                    <span style={getStatusBadgeStyle(member.employmentStatus)}>
                      {member.employmentStatus}
                    </span>
                  </td>
                  <td style={styles.tableCell}>
                    {member.schedulingEligible ? 'Yes' : 'No'}
                  </td>
                  <td style={styles.tableCell}>
                    {new Date(member.createdAt).toLocaleDateString()}
                  </td>
                  <td style={styles.tableCell}>
                    <div style={styles.actionButtons}>
                      <button
                        onClick={() => handleEditStaff(member)}
                        style={styles.editButton}
                        aria-label={`Edit ${member.name}`}
                      >
                        Edit
                      </button>
                      <button
                        onClick={() => handleDeactivateStaff(member.id)}
                        style={styles.deactivateButton}
                        aria-label={`Deactivate ${member.name}`}
                      >
                        Deactivate
                      </button>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {showDeactivateModal && deactivatingStaffId !== null && (
        <StaffDeactivateModal
          staffId={deactivatingStaffId}
          onConfirm={handleDeactivateConfirm}
          onCancel={() => {
            setShowDeactivateModal(false)
            setDeactivatingStaffId(null)
          }}
          isLoading={isLoading}
        />
      )}
    </div>
  )
}

const styles = {
  container: {
    maxWidth: '1200px',
    margin: '0 auto',
    padding: '2rem 1rem'
  },
  header: {
    display: 'flex',
    justifyContent: 'space-between',
    alignItems: 'center',
    marginBottom: '1.5rem'
  },
  title: {
    fontSize: '1.875rem',
    fontWeight: '700',
    color: '#1f2937',
    margin: 0
  },
  addButton: {
    padding: '0.625rem 1.25rem',
    fontSize: '0.875rem',
    fontWeight: '500',
    color: 'white',
    backgroundColor: '#2563eb',
    border: 'none',
    borderRadius: '6px',
    cursor: 'pointer',
    transition: 'background-color 0.15s'
  },
  successBanner: {
    backgroundColor: '#d1fae5',
    color: '#065f46',
    padding: '0.75rem 1rem',
    borderRadius: '6px',
    marginBottom: '1rem',
    fontSize: '0.875rem'
  },
  errorBanner: {
    backgroundColor: '#fee2e2',
    color: '#991b1b',
    padding: '0.75rem 1rem',
    borderRadius: '6px',
    marginBottom: '1rem',
    fontSize: '0.875rem'
  },
  filterBar: {
    display: 'flex',
    gap: '0.75rem',
    marginBottom: '1.5rem',
    flexWrap: 'wrap' as const
  },
  searchInput: {
    flex: '1',
    minWidth: '200px',
    padding: '0.5rem 0.75rem',
    fontSize: '0.875rem',
    border: '1px solid #d1d5db',
    borderRadius: '6px',
    boxSizing: 'border-box' as const
  },
  filterSelect: {
    padding: '0.5rem 0.75rem',
    fontSize: '0.875rem',
    border: '1px solid #d1d5db',
    borderRadius: '6px',
    backgroundColor: 'white',
    cursor: 'pointer'
  },
  searchButton: {
    padding: '0.5rem 1rem',
    fontSize: '0.875rem',
    fontWeight: '500',
    color: 'white',
    backgroundColor: '#2563eb',
    border: 'none',
    borderRadius: '6px',
    cursor: 'pointer',
    transition: 'background-color 0.15s'
  },
  clearButton: {
    padding: '0.5rem 1rem',
    fontSize: '0.875rem',
    fontWeight: '500',
    color: '#374151',
    backgroundColor: 'white',
    border: '1px solid #d1d5db',
    borderRadius: '6px',
    cursor: 'pointer',
    transition: 'background-color 0.15s'
  },
  loadingContainer: {
    backgroundColor: 'white',
    padding: '3rem',
    borderRadius: '8px',
    textAlign: 'center' as const
  },
  loadingText: {
    fontSize: '1rem',
    color: '#6b7280'
  },
  emptyState: {
    backgroundColor: 'white',
    padding: '3rem',
    borderRadius: '8px',
    textAlign: 'center' as const
  },
  emptyStateText: {
    fontSize: '1.125rem',
    fontWeight: '500',
    color: '#374151',
    marginBottom: '0.5rem'
  },
  emptyStateSubtext: {
    fontSize: '0.875rem',
    color: '#6b7280'
  },
  tableContainer: {
    backgroundColor: 'white',
    borderRadius: '8px',
    boxShadow: '0 1px 3px rgba(0,0,0,0.1)',
    overflowX: 'auto' as const
  },
  table: {
    width: '100%',
    borderCollapse: 'collapse' as const
  },
  tableHeaderRow: {
    borderBottom: '2px solid #e5e7eb'
  },
  tableHeader: {
    padding: '0.75rem 1rem',
    textAlign: 'left' as const,
    fontSize: '0.75rem',
    fontWeight: '600',
    color: '#6b7280',
    textTransform: 'uppercase' as const,
    letterSpacing: '0.05em'
  },
  tableRow: {
    borderBottom: '1px solid #e5e7eb',
    transition: 'background-color 0.15s'
  },
  tableCell: {
    padding: '1rem',
    fontSize: '0.875rem',
    color: '#374151'
  },
  actionButtons: {
    display: 'flex',
    gap: '0.5rem',
    flexWrap: 'wrap' as const
  },
  editButton: {
    padding: '0.375rem 0.75rem',
    fontSize: '0.75rem',
    fontWeight: '500',
    color: '#2563eb',
    backgroundColor: 'white',
    border: '1px solid #2563eb',
    borderRadius: '4px',
    cursor: 'pointer',
    transition: 'all 0.15s'
  },
  deactivateButton: {
    padding: '0.375rem 0.75rem',
    fontSize: '0.75rem',
    fontWeight: '500',
    color: '#dc2626',
    backgroundColor: 'white',
    border: '1px solid #dc2626',
    borderRadius: '4px',
    cursor: 'pointer',
    transition: 'all 0.15s'
  }
}

export default StaffManagementPage