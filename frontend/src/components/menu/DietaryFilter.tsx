import React from 'react';
import { ButtonGroup, ToggleButton, Button } from 'react-bootstrap';
import { Leaf, InfoCircle, Droplet, PatchCheck } from 'react-bootstrap-icons';

export interface DietaryFilterState {
    vegetarian: boolean;
    halal: boolean;
    glutenFree: boolean;
    dairyFree: boolean;
}

interface Props {
    filters: DietaryFilterState;
    onChange: (newFilters: DietaryFilterState) => void;
    onReset: () => void;
}

// Dietary filter component for displaying and selecting dietary restrictions
const DietaryFilter: React.FC<Props> = ({ filters, onChange, onReset }) => {
    const handleToggle = (key: keyof DietaryFilterState) => {
        onChange({ ...filters, [key]: !filters[key] });
    };

    const hasActiveFilters = Object.values(filters).some(Boolean);

    return (
        <div className="dietary-filter mb-4 d-flex align-items-center gap-3 flex-wrap">
            <span className="fw-bold">Dietary Restrictions:</span>

            <ButtonGroup className="gap-2">
                <ToggleButton id="filter-veg" type="checkbox" variant="outline-success"
                    checked={filters.vegetarian} value="1" onChange={() => handleToggle('vegetarian')} className="rounded-pill px-4">
                    <Leaf className="me-2" /> Vegetarian
                </ToggleButton>
                <ToggleButton id="filter-halal" type="checkbox" variant="outline-info"
                    checked={filters.halal} value="1" onChange={() => handleToggle('halal')} className="rounded-pill px-4">
                    <PatchCheck className="me-2" /> Halal
                </ToggleButton>
                <ToggleButton id="filter-gf" type="checkbox" variant="outline-warning"
                    checked={filters.glutenFree} value="1" onChange={() => handleToggle('glutenFree')} className="rounded-pill px-4">
                    <InfoCircle className="me-2" /> Gluten-free
                </ToggleButton>
                <ToggleButton id="filter-df" type="checkbox" variant="outline-primary"
                    checked={filters.dairyFree} value="1" onChange={() => handleToggle('dairyFree')} className="rounded-pill px-4">
                    <Droplet className="me-2" /> Dairy-free
                </ToggleButton>
            </ButtonGroup>

            {hasActiveFilters && (
                <Button variant="link" className="text-muted p-0 text-decoration-none" onClick={onReset}>
                    Clear filters
                </Button>
            )}
        </div>
    );
};

export default DietaryFilter;