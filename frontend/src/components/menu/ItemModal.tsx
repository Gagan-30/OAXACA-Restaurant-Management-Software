import React, { useState, useEffect } from 'react';
import { Modal, Button, Form } from 'react-bootstrap';
import type { MenuItem } from '../../types/MenuItem';
import { getMinimumMargin } from '../../services/managerService';

interface Props {
    show: boolean;
    onHide: () => void;
    onSave: (item: Omit<MenuItem, 'id'>) => void; // always return without ID
    item?: MenuItem; // if present, edit mode
}

const Allergen_List = ['Gluten', 'Dairy', 'Nuts', 'Fish', 'Eggs', 'Soy'] as const;
const ItemModal: React.FC<Props> = ({ show, onHide, onSave, item }) => {
    const [name, setName] = useState('');
    const [ingredientsText, setIngredientsText] = useState('');
    const [extraIngredientsText, setExtraIngredientsText] = useState('');
    const [bulkCostPrice, setBulkCostPrice] = useState('');
    const [quantityPerBulkPurchase, setQuantityPerBulkPurchase] = useState('');
    const [price, setPrice] = useState('');
    const [vegetarian, setVegetarian] = useState(false);
    const [halal, setHalal] = useState(false);
    const [category, setCategory] = useState<MenuItem['category']>('Appetizers');
    const [allergens, setAllergen] = useState<string[]>([]);
    const [calories, setCalories] = useState<number | ''>('');
    const [imageUrl, setImageUrl] = useState('');
    const [quantity, setQuantity] = useState<number | ''>('');
    const [lowStockThreshold, setLowStockThreshold] = useState<number | ''>('');
    const [estimatedCookingTime, setEstimatedCookingTime] = useState<number | ''>('');
    const [validationMessage, setValidationMessage] = useState<string | null>(null);
    const [minMargin, setMinMargin] = useState(60); // Default to 60 until fetched
    const parsedBulkCostPrice = Number(bulkCostPrice);
    const parsedQuantityPerBulkPurchase = Number(quantityPerBulkPurchase);
    const parsedPrice = Number(price);

    const unitCost = (parsedBulkCostPrice > 0 && parsedQuantityPerBulkPurchase > 0)
        ? parsedBulkCostPrice / parsedQuantityPerBulkPurchase
        : 0;

    const profitMargin = (parsedPrice > 0 && unitCost > 0)
        ? ((parsedPrice - unitCost) / parsedPrice) * 100
        : 0;

    const hasValidInputs = parsedBulkCostPrice > 0 && parsedQuantityPerBulkPurchase > 0 && parsedPrice > 0;
    const isMarginValid = profitMargin >= minMargin;


    // Fetches the dynamic minimum profit margin on every component load
    useEffect(() => {
        getMinimumMargin().then(m => setMinMargin(m * 100)).catch(console.error);
    }, []);

    // Prefill fields if editing
    useEffect(() => {
        if (item) {
            // eslint-disable-next-line react-hooks/set-state-in-effect
            setName(item.name);
            setIngredientsText((item.ingredients ?? []).join(', '));
            setExtraIngredientsText((item.extraIngredients ?? []).join(', '));
            setBulkCostPrice(item.bulkCostPrice !== undefined && item.bulkCostPrice !== null ? String(item.bulkCostPrice) : '');
            setQuantityPerBulkPurchase(item.quantityPerBulk !== undefined && item.quantityPerBulk !== null
                ? String(item.quantityPerBulk)
                : '');
            setPrice(item.sellingPrice !== undefined && item.sellingPrice !== null
                ? String(item.sellingPrice)
                : String(item.price));
            setVegetarian(item.vegetarian ?? false);
            setHalal(item.halal ?? false);
            setCategory(item.category);
            setAllergen(item.allergens ?? []);
            setCalories(item.calories ?? '');
            setImageUrl(item.imageUrl || '');
            setQuantity(item.quantity ?? '');
            setLowStockThreshold(item.lowStockThreshold ?? '');
            setEstimatedCookingTime(item.estimatedCookingTime ?? '');
        } else {
            setName('');
            setIngredientsText('');
            setExtraIngredientsText('');
            setBulkCostPrice('');
            setQuantityPerBulkPurchase('');
            setPrice('');
            setVegetarian(false);
            setHalal(false);
            setCategory('Appetizers');
            setAllergen([]);
            setCalories('');
            setImageUrl('');
            setQuantity('');
            setLowStockThreshold('');
            setEstimatedCookingTime('');
        }
    }, [item, show]);

    // Handles saving the menu item
    const handleSave = () => {
        setValidationMessage(null);

        if (!name.trim()) {
            setValidationMessage('Please enter a name for the menu item.');
            return;
        }

        if (bulkCostPrice === '' || quantityPerBulkPurchase === '' || price === '') {
            setValidationMessage('Please fill in all pricing fields.');
            return;
        }

        if (Number.isNaN(parsedBulkCostPrice) || parsedBulkCostPrice < 0) {
            setValidationMessage('Bulk cost price must be 0 or greater.');
            return;
        }

        if (Number.isNaN(parsedQuantityPerBulkPurchase) || !Number.isInteger(parsedQuantityPerBulkPurchase) || parsedQuantityPerBulkPurchase <= 0) {
            setValidationMessage('Quantity per bulk must be a whole number greater than 0.');
            return;
        }

        if (Number.isNaN(parsedPrice) || parsedPrice <= 0) {
            setValidationMessage('Selling price must be greater than 0.');
            return;
        }

        if (!isMarginValid) {
            setValidationMessage(`Profit margin must be at least ${minMargin.toFixed(0)}%. Please adjust the prices.`);
            return;
        }

        if (calories !== '' && (Number.isNaN(Number(calories)) || Number(calories) < 0)) {
            setValidationMessage('Calories must be 0 or greater.');
            return;
        }

        if (estimatedCookingTime !== '' && (Number.isNaN(Number(estimatedCookingTime)) || Number(estimatedCookingTime) < 0)) {
            setValidationMessage('Cooking time must be 0 or greater.');
            return;
        }

        if (quantity !== '' && (Number.isNaN(Number(quantity)) || Number(quantity) < 0)) {
            setValidationMessage('Quantity in stock must be 0 or greater.');
            return;
        }

        if (lowStockThreshold !== '' && (Number.isNaN(Number(lowStockThreshold)) || Number(lowStockThreshold) < 0)) {
            setValidationMessage('Low stock threshold must be 0 or greater.');
            return;
        }

        // Split ingredients by comma and trim whitespace
        const ingredients = ingredientsText
            .split(',')
            .map((value) => value.trim())
            .filter(Boolean);

        // Split extra ingredients by comma and trim whitespace
        const extraIngredients = extraIngredientsText
            .split(',')
            .map((value) => value.trim())
            .filter(Boolean);

        // Prepare data to save
        const dataToSave = {
            name: name.trim(),
            ingredients,
            extraIngredients,
            bulkCostPrice: parsedBulkCostPrice,
            quantityPerBulk: parsedQuantityPerBulkPurchase,
            price: parsedPrice,
            sellingPrice: parsedPrice,
            category,
            vegetarian,
            halal,
            glutenFree: !allergens.includes('Gluten'),
            dairyFree: !allergens.includes('Dairy'),
            available: item?.available ?? true,
            allergens,
            calories: calories === '' ? 0 : Number(calories),
            quantity: quantity === '' ? 0 : Number(quantity),
            lowStockThreshold: lowStockThreshold === '' ? 10 : Number(lowStockThreshold),
            estimatedCookingTime: estimatedCookingTime === '' ? 10 : Number(estimatedCookingTime),
            imageUrl: imageUrl.trim() || item?.imageUrl || undefined
        };
        onSave(dataToSave as Omit<MenuItem, 'id'>);
        onHide();
    };

    // Toggles an allergen for the menu item
    const toggleAllergen = (allergen: string) => {
        if (allergens.includes(allergen)) {
            setAllergen(prev => prev.filter(a => a !== allergen));
        } else {
            setAllergen(prev => [...prev, allergen]);
        }
    }

    return (<Modal show={show} onHide={onHide} centered>
        <Modal.Header closeButton>
            <Modal.Title>{item ? 'Edit Menu Item' : 'Add Menu Item'}</Modal.Title>
        </Modal.Header>

        <Modal.Body>
            <Form>
                {/* Name */}
                <Form.Group className="mb-3">
                    <Form.Label>Name</Form.Label>
                    <Form.Control
                        value={name}
                        onChange={(e) => setName(e.target.value)}
                        placeholder="Food name"
                    />
                </Form.Group>

                {/* Category */}
                <Form.Group className="mb-3">
                    <Form.Label>Category</Form.Label>
                    <Form.Select
                        value={category}
                        onChange={(e) => setCategory(e.target.value as MenuItem['category'])}
                    >
                        <option value="Appetizers">Appetizers</option>
                        <option value="Main Course">Main Course</option>
                        <option value="Side">Side</option>
                        <option value="Dessert">Dessert</option>
                        <option value="Beverage">Beverage</option>
                    </Form.Select>
                </Form.Group>

                {/* Ingredients */}
                <Form.Group className="mb-3">
                    <Form.Label>Ingredients (comma-separated)</Form.Label>
                    <Form.Control
                        type="text"
                        value={ingredientsText}
                        onChange={(e) => setIngredientsText(e.target.value)}
                        placeholder="e.g. Chicken, Garlic, Butter"
                    />
                </Form.Group>

                {/* Extra Ingredients */}
                <Form.Group className="mb-3">
                    <Form.Label>Extra Ingredients (comma-separated)</Form.Label>
                    <Form.Control
                        type="text"
                        value={extraIngredientsText}
                        onChange={(e) => setExtraIngredientsText(e.target.value)}
                        placeholder="e.g. Extra cheese, Jalapeños"
                    />
                </Form.Group>

                {/* Bulk Cost Price */}
                <Form.Group className="mb-3">
                    <Form.Label>Bulk Cost Price (£)</Form.Label>
                    <Form.Control
                        type="number"
                        step="0.01"
                        min="0"
                        value={bulkCostPrice}
                        onChange={(e) => setBulkCostPrice(e.target.value)}
                        placeholder="e.g. 50"
                    />
                </Form.Group>

                {/* Quantity per Bulk Purchase */}
                <Form.Group className="mb-3">
                    <Form.Label>Quantity per Bulk Purchase</Form.Label>
                    <Form.Control
                        type="number"
                        step="1"
                        min="1"
                        value={quantityPerBulkPurchase}
                        onChange={(e) => setQuantityPerBulkPurchase(e.target.value)}
                        placeholder="e.g. 20"
                    />
                </Form.Group>

                {/* Selling Price */}
                <Form.Group className="mb-3">
                    <Form.Label>Selling Price (£)</Form.Label>
                    <Form.Control
                        type="number"
                        step="0.01"
                        min="0"
                        value={price}
                        onChange={(e) => setPrice(e.target.value)}
                        placeholder="e.g. 6.50"
                    />
                </Form.Group>

                <div className="bg-light p-3 rounded mb-4 border mt-2">
                    <h6 className="fw-bold mb-3 border-bottom pb-2">Pricing Overview</h6>
                    <ul className="list-unstyled mb-0" style={{ fontSize: '1.05rem' }}>
                        <li className="mb-2">
                            Unit Cost: <strong>£{unitCost.toFixed(2)}</strong>
                        </li>
                        <li className="mb-2">
                            Selling Price: <strong>£{parsedPrice > 0 ? parsedPrice.toFixed(2) : '0.00'}</strong>
                        </li>
                        <li>
                            Profit Margin: {' '}
                            <strong className={isMarginValid ? 'text-success' : 'text-danger'}>
                                {profitMargin.toFixed(0)}%
                            </strong>
                        </li>
                    </ul>

                    {hasValidInputs && !isMarginValid && (
                        <div className="alert alert-danger mt-3 mb-0 py-2 small fw-bold">
                            <i className="bi bi-exclamation-triangle-fill me-2"></i>
                            Warning: Profit margin must be at least {minMargin.toFixed(0)}%.
                        </div>
                    )}
                </div>

                {/* ImageUrl */}
                <Form.Group className="mb-3">
                    <Form.Label>Image URL</Form.Label>
                    <Form.Control
                        type="text"
                        value={imageUrl}
                        onChange={(e) => setImageUrl(e.target.value)}
                    />
                </Form.Group>

                {/* Calories */}
                <Form.Group className="mb-3">
                    <Form.Label>Calories (kcal)</Form.Label>
                    <Form.Control
                        type="number"
                        placeholder="e.g. 450"
                        value={calories}
                        onChange={(e) => setCalories(e.target.value === '' ? '' : Number(e.target.value))}
                    />
                </Form.Group>

                {/* Estimated Cooking Time */}
                <Form.Group className="mb-3">
                    <Form.Label>Estimated Cooking Time (mins)</Form.Label>
                    <Form.Control
                        type="number"
                        placeholder="e.g. 15"
                        value={estimatedCookingTime}
                        onChange={(e) => setEstimatedCookingTime(e.target.value === '' ? '' : Number(e.target.value))}
                    />
                </Form.Group>

                {/* Quantity in Stock */}
                <Form.Group className="mb-3">
                    <Form.Label>Quantity in Stock</Form.Label>
                    <Form.Control
                        type="number" placeholder="e.g. 50" value={quantity}
                        onChange={(e) => setQuantity(e.target.value === '' ? '' : Number(e.target.value))}
                    />
                </Form.Group>

                {/* Low Stock Threshold */}
                <Form.Group className="mb-3">
                    <Form.Label>Low Stock Threshold</Form.Label>
                    <Form.Control
                        type="number" placeholder="e.g. 10" value={lowStockThreshold}
                        onChange={(e) => setLowStockThreshold(e.target.value === '' ? '' : Number(e.target.value))}
                    />
                </Form.Group>

                {/* Display Order */}
                <div className="d-flex flex-wrap gap-4 mt-3 mb-3">
                    <Form.Check
                        type="checkbox"
                        label="Vegetarian"
                        checked={vegetarian}
                        onChange={(e) => setVegetarian(e.target.checked)}
                    />
                    <Form.Check
                        type="checkbox"
                        label="Halal"
                        checked={halal}
                        onChange={(e) => setHalal(e.target.checked)}
                    />
                </div>

                {/* Allergens */}
                <Form.Group className="mb-3">
                    <Form.Label>Allergens</Form.Label>
                    <div className="d-flex flex-wrap gap-2">
                        {Allergen_List.map(a => (
                            <Form.Check
                                key={a}
                                type="checkbox"
                                label={a}
                                checked={allergens.includes(a)}
                                onChange={() => toggleAllergen(a)}
                            />
                        ))}
                    </div>

                </Form.Group>

                {validationMessage && (
                    <div className="alert alert-danger py-2 mt-3 mb-0 small">
                        <strong>Required:</strong> {validationMessage}
                    </div>
                )}
            </Form>
        </Modal.Body>

        <Modal.Footer>
            <Button variant="secondary" onClick={onHide}>
                Cancel
            </Button>
            <Button variant="primary" onClick={handleSave}>
                {item ? 'Save Changes' : 'Add Item'}
            </Button>
        </Modal.Footer>
    </Modal>);
};

export default ItemModal;