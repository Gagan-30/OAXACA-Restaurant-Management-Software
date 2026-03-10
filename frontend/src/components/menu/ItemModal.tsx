import React, {useState, useEffect} from 'react';
import {Modal, Button, Form} from 'react-bootstrap';
import type {MenuItem} from '../../types/MenuItem';

interface Props {
    show: boolean;
    onHide: () => void;
    onSave: (item: Omit<MenuItem, 'id'>) => void; // always return without ID
    item?: MenuItem; // if present, edit mode
}

const Allergen_List = ['Gluten', 'Dairy', 'Nuts', 'Fish', 'Eggs', 'Soy'] as const;
const ItemModal: React.FC<Props> = ({show, onHide, onSave, item}) => {
    const [name, setName] = useState('');
    const [ingredientsText, setIngredientsText] = useState('');
    const [extraIngredientsText, setExtraIngredientsText] = useState('');
    const [price, setPrice] = useState<number>(0);
    const [vegetarian, setVegetarian] = useState(false);
    const [category, setCategory] = useState<MenuItem['category']>('Appetizers');
    const [allergens, setAllergen] = useState<string[]>([]);
    const [calories, setCalories] = useState<number | ''>('');
    const [imageUrl, setImageUrl] = useState('');


    // Prefill fields if editing
    useEffect(() => {
        if (item) {
            // eslint-disable-next-line react-hooks/set-state-in-effect
            setName(item.name);
            setIngredientsText((item.ingredients ?? []).join(', '));
            setExtraIngredientsText((item.extraIngredients ?? []).join(', '));
            setPrice(item.price);
            setVegetarian(item.vegetarian ?? false);
            setCategory(item.category);
            setAllergen(item.allergens ?? []);
            setCalories(item.calories ?? '');
            setImageUrl(item.imageUrl || '');
        } else {
            setName('');
            setIngredientsText('');
            setExtraIngredientsText('');
            setPrice(0);
            setVegetarian(false);
            setCategory('Appetizers');
            setAllergen([]);
            setCalories('');
            setImageUrl('');
        }
    }, [item, show]);

    const handleSave = () => {
        if (!name.trim() || price <= 0) return;

        const ingredients = ingredientsText
            .split(',')
            .map((value) => value.trim())
            .filter(Boolean);

        const extraIngredients = extraIngredientsText
            .split(',')
            .map((value) => value.trim())
            .filter(Boolean);

        const dataToSave = {
            name: name.trim(),
            ingredients,
            extraIngredients,
            price,
            category,
            vegetarian,
            available: item?.available ?? true,
            allergens,
            calories: calories === '' ? 0 : Number(calories),
            imageUrl: imageUrl.trim() || item?.imageUrl || undefined
        };
        // log to check if item saved correctly
        console.log('Saving menu item with data:', dataToSave); 
        onSave(dataToSave);
        onHide();
    };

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

                <Form.Group className="mb-3">
                    <Form.Label>Ingredients (comma-separated)</Form.Label>
                    <Form.Control
                        type="text"
                        value={ingredientsText}
                        onChange={(e) => setIngredientsText(e.target.value)}
                        placeholder="e.g. Chicken, Garlic, Butter"
                    />
                </Form.Group>

                <Form.Group className="mb-3">
                    <Form.Label>Extra Ingredients (comma-separated)</Form.Label>
                    <Form.Control
                        type="text"
                        value={extraIngredientsText}
                        onChange={(e) => setExtraIngredientsText(e.target.value)}
                        placeholder="e.g. Extra cheese, Jalapeños"
                    />
                </Form.Group>

                {/* Price */}
                <Form.Group className="mb-3">
                    <Form.Label>Price (£)</Form.Label>
                    <Form.Control
                        type="number"
                        step="0.01"
                        value={price}
                        onChange={(e) => setPrice(Number(e.target.value))}
                    />
                </Form.Group>

                {/* ImageUrl */}
                <Form.Group className="mb-3">
                    <Form.Label>Image URL</Form.Label>
                    <Form.Control
                        type="text"
                        value={imageUrl}
                        onChange={(e) => setImageUrl(e.target.value)}
                    />
                </Form.Group>

                <Form.Group className="flex-fill">
                    <Form.Label>Calories (kcal)</Form.Label>
                    <Form.Control
                        type="number"
                        placeholder="e.g. 450"
                        value={calories}
                        onChange={(e) => setCalories(e.target.value === '' ? '' : Number(e.target.value))}
                    />
                </Form.Group>

                <Form.Group className="mb-3 mt-3">
                    <Form.Check
                        type="checkbox"
                        label="Vegetarian"
                        checked={vegetarian}
                        onChange={(e) => setVegetarian(e.target.checked)}
                    />
                </Form.Group>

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