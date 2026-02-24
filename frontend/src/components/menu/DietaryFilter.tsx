import React from 'react';
import { ButtonGroup, ToggleButton, Button } from 'react-bootstrap';

export interface DietaryFilterState {
    vegetarian: boolean;
    glutenFree: boolean;
    dairyFree: boolean;
}

interface Props {
    filters: DietaryFilterState;
    onChange: (newFilters: DietaryFilterState) => void;
    onReset: () => void;
}

const DietaryFilter: React.FC<Props> = ({ filters, onChange, onReset }) => {
    const handleToggle = (key: keyof DietaryFilterState) => {
        onChange({ ...filters, [key]: !filters[key] });
    };

    const hasActiveFilters = Object.values(filters).some(Boolean);

    return (
        <div className="dietary-filter mb-4 d-flex align-items-center gap-3 flex-wrap">
            <span className="fw-bold">Dietary Filters:</span>

            <ButtonGroup>
                <ToggleButton id="filter-veg" type="checkbox" variant="outline-success" 
                checked={filters.vegetarian} value="1" onChange={() => handleToggle('vegetarian')}>
                    Vegetarian
                </ToggleButton>
                <ToggleButton id="filter-gf" type="checkbox" variant="outline-warning"
                    checked={filters.glutenFree} value="1" onChange={() => handleToggle('glutenFree')}>
                    Gluten-free
                </ToggleButton>
                <ToggleButton id="filter-df" type="checkbox" variant="outline-info"
                    checked={filters.dairyFree} value="1" onChange={() => handleToggle('dairyFree')}>
                    Dairy-free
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