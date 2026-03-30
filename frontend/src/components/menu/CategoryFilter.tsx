import React from 'react';
import { ButtonGroup, ToggleButton } from 'react-bootstrap';
import { Egg, CupStraw, ListStars, Cake, Speedometer2 } from 'react-bootstrap-icons';

export type Category = 'All' | 'Appetizers' | 'Main Course' | 'Side' | 'Beverage' | 'Dessert';

interface Props {
    selectedCategory: Category;
    onCategoryChange: (category: Category) => void;
}

// Category filter component for displaying and selecting menu categories
const CategoryFilter: React.FC<Props> = ({ selectedCategory, onCategoryChange }) => {
    const categories: { name: Category; icon: React.ReactNode }[] = [
        { name: 'All', icon: <ListStars className="me-2" /> },
        { name: 'Appetizers', icon: <Speedometer2 className="me-2" /> },
        { name: 'Main Course', icon: <Egg className="me-2" /> },
        { name: 'Side', icon: <ListStars className="me-2" /> },
        { name: 'Beverage', icon: <CupStraw className="me-2" /> },
        { name: 'Dessert', icon: <Cake className="me-2" /> },
    ];

    return (
        <div className="category-filter mb-4 overflow-auto pb-2">
            <h5 className="fw-bold mb-3">Categories</h5>
            <ButtonGroup className="d-flex gap-2">
                {categories.map((cat) => (
                    <ToggleButton
                        key={cat.name}
                        id={`cat-${cat.name}`}
                        type="radio"
                        variant={selectedCategory === cat.name ? "primary" : "outline-secondary"}
                        name="category-radio"
                        value={cat.name}
                        checked={selectedCategory === cat.name}
                        onChange={(e) => onCategoryChange(e.currentTarget.value as Category)}
                        className="rounded-pill px-4 py-2 d-flex align-items-center flex-shrink-0"
                    >
                        {cat.icon} {cat.name}
                    </ToggleButton>
                ))}
            </ButtonGroup>
        </div>
    );
};

export default CategoryFilter;
