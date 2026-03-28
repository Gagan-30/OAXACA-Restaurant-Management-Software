import React, {useState} from 'react';
import {Card, Badge, Button, Form, InputGroup} from 'react-bootstrap';
import type {MenuItem} from '../../types/MenuItem';
import ItemModal from './ItemModal';
import './MenuList.css';
import {deleteMenuItem, updateMenuItem} from "../../services/menuService.ts";

type Props = {
    items: MenuItem[]; setItems: React.Dispatch<React.SetStateAction<MenuItem[]>>; readonly?: boolean; // optional prop to disable editing
    onAddToBasket: (item: MenuItem, quantity: number) => void;
};

const MenuList: React.FC<Props> = ({items, setItems, readonly = false, onAddToBasket}) => {
    const [editingItem, setEditingItem] = useState<MenuItem | null>(null);
    const [failedImages, setFailedImages] = useState<Record<string, boolean>>({});

    const getImageSources = (rawUrl?: string): { primary?: string; fallback?: string } => {
        const trimmed = rawUrl?.trim();
        if (!trimmed) {
            return {};
        }

        const backendOrigin = 'http://localhost:2800';
        const isUnixAbsolutePath = trimmed.startsWith('/home/') || trimmed.startsWith('/Users/');
        const isWindowsAbsolutePath = /^[a-zA-Z]:\\/.test(trimmed);
        if (isUnixAbsolutePath || isWindowsAbsolutePath) {
            const proxied = `${backendOrigin}/menuitems/image?path=${encodeURIComponent(trimmed)}`;
            return { primary: proxied };
        }

        if (/^(https?:)?\/\//i.test(trimmed) || trimmed.startsWith('data:')) {
            return { primary: trimmed };
        }

        const path = trimmed.startsWith('/') ? trimmed : `/${trimmed.replace(/^\/+/, '')}`;
        const frontendOrigin = window.location.origin;

        return {
            primary: `${frontendOrigin}${path}`,
            fallback: `${backendOrigin}${path}`,
        };
    };

    // Individual quantities for each Item
    const [quantity, setQuantity] = useState<Record<string, number>>({});
    const getQty = (id: string) => quantity[id] || 1;
    const updateQty = (id: string, val: number) => {
        const newQty = Math.max(1, Math.min(100, val));
        setQuantity(prev => ({ ...prev, [id]: newQty }));
    }

    const toggleAvailability = async (id: string) => {
        const itemToUpdate = items.find(i => i.id === id);
        if (!itemToUpdate) return;

        // Create the updated object
        const updatedItem = {...itemToUpdate, available: !itemToUpdate.available};

        try {
            // Sync with backend
            await updateMenuItem(id, updatedItem);
            // If successful, update local state
            setItems(prev => prev.map(i => (i.id === id ? updatedItem : i)));
        } catch (error) {
            console.error('Failed to toggle availability:', error);
        }
    };

    const deleteItem = async (id: string) => {
        try {
            await deleteMenuItem(id);
            setItems(prev => prev.filter(i => i.id !== id));
        } catch (error) {
            console.error('Failed to delete menu item:', error);
        }
    };

    const saveEdit = async (data: Omit<MenuItem, 'id'>) => {
        if (!editingItem) return;

        // Construct the item to send
        const updatedItem: MenuItem = {...data, id: editingItem.id};

        try {
            // 1. Send to backend
            await updateMenuItem(editingItem.id, updatedItem);

            // 2. Update local state
            // Since our service now handles types correctly, this match will work:
            setItems(prev => prev.map(i => (i.id === editingItem.id ? updatedItem : i)));

            setEditingItem(null);
        } catch (error) {
            console.error('Failed to save edits:', error);
        }
    };

    return (<>
        <div className="menu-list">
            {items.map(item => {
                const { primary, fallback } = getImageSources(item.imageUrl);
                const imageKey = `${item.id}:${item.imageUrl?.trim() ?? ''}`;
                const shouldShowImage = Boolean(primary) && !failedImages[imageKey];

                return (<Card
                    key={item.id}
                    className={`menu-item-card ${item.available ? 'available' : 'unavailable'}`}
                >
                    <Card.Body className="menu-card-body">
                    {shouldShowImage && (
                        <div className="menu-item-image-wrapper">
                            <img
                                src={primary}
                                alt={item.name}
                                className="menu-item-image"
                                onError={(event) => {
                                    const img = event.currentTarget;
                                    const hasRetried = img.dataset.retried === 'true';

                                    if (fallback && !hasRetried) {
                                        img.dataset.retried = 'true';
                                        img.src = fallback;
                                        return;
                                    }

                                    setFailedImages(prev => ({ ...prev, [imageKey]: true }));
                                }}
                            />
                        </div>
                    )}

                    {/* Top row: Name + Available badge, Price */}
                    <div className="d-flex justify-content-between align-items-center mb-2">
                        <div className="d-flex align-items-center gap-3">
                            <h5 className="mb-0">{item.name}</h5>
                            <Badge
                                bg={item.available ? 'success' : 'danger'}
                                className="status-label"
                            >
                                {item.available ? 'Available' : 'Unavailable'}
                            </Badge>
                        </div>
                        <div className="d-flex align-items-center gap-2">
                            <h5 className="mb-0">£{item.price.toFixed(2)}</h5>
                            {item.calories !== undefined && item.calories !== null && (
                                <Badge bg="light" text="dark" className="border fw-normal" >
                                    {item.calories} kcal
                                </Badge>
                            )}
                            <Badge bg="light" text="dark" className="border fw-normal">
                                ⏱️ {item.estimatedCookingTime}m
                            </Badge>
                        </div>
                    </div>

                    {/* Category */}
                    <Badge bg="info">{item.category}</Badge>

                    {/* Ingredients */}
                    {item.ingredients && item.ingredients.length > 0 && (
                        <p className="mt-2 text-muted">Ingredients: {item.ingredients.join(', ')}</p>
                    )}

                    {/* Dietary Restriction */}
                    {item.vegetarian && (<div className="mt-2 d-flex flex-wrap gap-1">
                        <Badge bg="success" className="fw-normal">
                            Vegetarian
                        </Badge>
                    </div>)}

                    {/* Allergens */}
                    {item.allergens && item.allergens.length > 0 && (<div className="mt-2 d-flex flex-wrap gap-1">
                        {item.allergens.map(a => (<Badge key={a} bg="danger" className="fw-normal">
                            {a}
                        </Badge>))}
                    </div>)}

                    {/* Divider */}
                    {!readonly && <hr className="menu-card-divider"/>}

                    {/* Actions */}
                    {!readonly && (<div className="d-flex justify-content-between align-items-center mt-2">
                        <Form.Check
                            type="switch"
                            label="Available"
                            checked={item.available}
                            onChange={() => toggleAvailability(item.id)}
                        />
                        <div className="d-flex gap-2">
                            <Button
                                size="sm"
                                variant="primary"
                                onClick={() => setEditingItem(item)}
                            >
                                Edit
                            </Button>
                            <Button
                                size="sm"
                                variant="danger"
                                onClick={() => deleteItem(item.id)}
                            >
                                Delete
                            </Button>
                        </div>
                    </div>)}
                    {readonly && (
                        <div className="mt-auto d-flex justify-content-end align-items-center gap-2 mt-3">
                            {/* Quantity Selector Group */}
                            <InputGroup style={{ width: '130px' }} size="sm">
                                <Button
                                    variant="outline-secondary"
                                    onClick={() => updateQty(item.id, getQty(item.id) - 1)}
                                >
                                    -
                                </Button>
                                <Form.Control
                                    className="text-center"
                                    value={getQty(item.id)}
                                    onChange={(e) => updateQty(item.id, parseInt(e.target.value) || 1)}
                                />
                                <Button
                                    variant="outline-secondary"
                                    onClick={() => updateQty(item.id, getQty(item.id) + 1)}
                                >
                                    +
                                </Button>
                            </InputGroup>

                            <Button
                                variant="success"
                                onClick={() => {
                                    onAddToBasket(item, getQty(item.id));
                                    // Optional: reset qty to 1 after adding
                                    updateQty(item.id, 1);
                                }}
                            >
                                Add To Basket
                            </Button>
                        </div>
                    )}
                    </Card.Body>
                </Card>);
            })}
        </div>

        {/* Edit Item Modal */}
        {editingItem && (<ItemModal
            show={true}
            onHide={() => setEditingItem(null)}
            item={editingItem}
            onSave={saveEdit}
        />)}
    </>);
};

export default MenuList;