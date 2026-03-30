import React, { useState } from 'react';
import { Badge, Button, Form } from 'react-bootstrap';
import { Fire, Clock, CheckCircleFill, XCircleFill, Trash, PencilSquare, Plus, Dash } from 'react-bootstrap-icons';
import type { MenuItem } from '../../types/MenuItem';
import ItemModal from './ItemModal';
import './MenuList.css';
import { deleteMenuItem, updateMenuItem } from "../../services/menuService.ts";

type Props = {
    items: MenuItem[]; setItems: React.Dispatch<React.SetStateAction<MenuItem[]>>; readonly?: boolean; // optional prop to disable editing
    onAddToBasket: (item: MenuItem, quantity: number) => void;
};

const MenuList: React.FC<Props> = ({ items, setItems, readonly = false, onAddToBasket }) => {
    const [editingItem, setEditingItem] = useState<MenuItem | null>(null);
    const [failedImages, setFailedImages] = useState<Record<string, boolean>>({});

    // Gets the image sources for a menu item
    const getImageSources = (rawUrl?: string): { primary?: string; fallback?: string } => {
        const trimmed = rawUrl?.trim();
        if (!trimmed) {
            return {};
        }

        const backendOrigin = 'http://localhost:2800';
        // Check if the path is an absolute path on the server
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

    // Toggles the availability of a menu item
    const toggleAvailability = async (id: string) => {
        const itemToUpdate = items.find(i => i.id === id);
        if (!itemToUpdate) return;

        // Create the updated object
        const updatedItem = { ...itemToUpdate, available: !itemToUpdate.available };

        try {
            // Sync with backend
            await updateMenuItem(id, updatedItem);
            // If successful, update local state
            setItems(prev => prev.map(i => (i.id === id ? updatedItem : i)));
        } catch (error) {
            console.error('Failed to toggle availability:', error);
        }
    };

    // Deletes a menu item
    const deleteItem = async (id: string) => {
        try {
            await deleteMenuItem(id);
            setItems(prev => prev.filter(i => i.id !== id));
        } catch (error) {
            console.error('Failed to delete menu item:', error);
        }
    };

    // Saves the edited menu item
    const saveEdit = async (data: Omit<MenuItem, 'id'>) => {
        if (!editingItem) return;

        // Construct the item to send
        const updatedItem: MenuItem = { ...data, id: editingItem.id };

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

                return (
                    <div
                        key={item.id}
                        className={`menu-item-card ${item.available ? 'available' : 'unavailable'}`}
                    >
                        <div className="unavailable-shade" />

                        <div className="menu-item-image-wrapper">
                            <div className="image-overlay-badges">
                                <div className="category-badge-glass">{item.category}</div>
                                <div className="price-tag-glass">£{item.price.toFixed(2)}</div>
                            </div>

                            {shouldShowImage ? (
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
                            ) : (
                                <div className="d-flex align-items-center justify-content-center h-100 bg-light text-muted">
                                    No Image
                                </div>
                            )}
                        </div>

                        <div className="menu-card-body">
                            <h3 className="menu-item-title">{item.name}</h3>

                            <div className="menu-item-meta">
                                {item.calories !== undefined && item.calories !== null && (
                                    <div className="meta-info-pill">
                                        <Fire className="me-1 text-orange" /> {item.calories} kcal
                                    </div>
                                )}
                                <div className="meta-info-pill">
                                    <Clock className="me-1" /> {item.estimatedCookingTime}m
                                </div>
                                <div className="meta-info-pill">
                                    {item.available && (item.quantity === null || item.quantity === undefined || item.quantity > 0) ? (
                                        <span className="text-success d-flex align-items-center gap-1">
                                            <CheckCircleFill size={12} /> Available
                                        </span>
                                    ) : (
                                        <span className="text-danger d-flex align-items-center gap-1">
                                            <XCircleFill size={12} /> {(item.available && item.quantity !== null && item.quantity !== undefined && item.quantity <= 0) ? 'Out of Stock' : 'Unavailable'}
                                        </span>
                                    )}
                                </div>
                            </div>

                            <p className="menu-item-description">
                                {item.ingredients && item.ingredients.length > 0
                                    ? `Crafted with ${item.ingredients.join(', ')}.`
                                    : 'A signature dish prepared with the finest fresh ingredients.'}
                            </p>

                            <div className="dietary-badges">
                                {item.vegetarian && (
                                    <Badge bg="success" className="rounded-pill px-3 py-2 fw-medium d-flex align-items-center gap-1">
                                        <span className="dot" /> Vegetarian
                                    </Badge>
                                )}
                                {item.halal && (
                                    <Badge bg="info" className="rounded-pill px-3 py-2 fw-medium d-flex align-items-center gap-1">
                                        Halal
                                    </Badge>
                                )}
                                {item.glutenFree && (
                                    <Badge bg="secondary" className="rounded-pill px-3 py-2 fw-medium d-flex align-items-center gap-1">
                                        Gluten-Free
                                    </Badge>
                                )}
                                {item.dairyFree && (
                                    <Badge bg="primary" className="rounded-pill px-3 py-2 fw-medium d-flex align-items-center gap-1">
                                        Dairy-Free
                                    </Badge>
                                )}
                                {item.allergens?.map(a => (
                                    <Badge key={a} bg="warning" text="dark" className="rounded-pill px-3 py-2 fw-medium d-flex align-items-center gap-1">
                                        <span className="dot" /> {a}
                                    </Badge>
                                ))}
                            </div>

                            <div className="menu-card-actions">
                                {!readonly ? (
                                    <div className="d-flex justify-content-between align-items-center">
                                        <Form.Check
                                            type="switch"
                                            id={`avail-switch-${item.id}`}
                                            label="Active"
                                            checked={item.available}
                                            onChange={() => toggleAvailability(item.id)}
                                            className="fw-semibold text-muted"
                                        />
                                        <div className="mgmt-pills">
                                            <Button
                                                variant="outline-primary"
                                                className="btn-mgmt d-flex align-items-center gap-1"
                                                onClick={() => setEditingItem(item)}
                                            >
                                                <PencilSquare size={14} /> Edit
                                            </Button>
                                            <Button
                                                variant="outline-danger"
                                                className="btn-mgmt d-flex align-items-center gap-1"
                                                onClick={() => deleteItem(item.id)}
                                            >
                                                <Trash size={14} /> Delete
                                            </Button>
                                        </div>
                                    </div>
                                ) : (
                                    <div className="d-flex justify-content-between align-items-center gap-2">
                                        <div className="qty-selector">
                                            <button
                                                className="qty-btn"
                                                onClick={() => updateQty(item.id, getQty(item.id) - 1)}
                                            >
                                                <Dash />
                                            </button>
                                            <input
                                                type="text"
                                                className="qty-input"
                                                value={getQty(item.id)}
                                                readOnly
                                            />
                                            <button
                                                className="qty-btn"
                                                onClick={() => updateQty(item.id, getQty(item.id) + 1)}
                                            >
                                                <Plus />
                                            </button>
                                        </div>

                                        <button
                                            className="btn-premium-add"
                                            disabled={!item.available || (item.quantity !== null && item.quantity !== undefined && item.quantity <= 0)}
                                            onClick={() => {
                                                onAddToBasket(item, getQty(item.id));
                                                updateQty(item.id, 1);
                                            }}
                                        >
                                            Add to Basket
                                        </button>
                                    </div>
                                )}
                            </div>
                        </div>
                    </div>
                );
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